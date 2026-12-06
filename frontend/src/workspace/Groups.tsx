import { useCallback, useState } from 'react'
import { ApiError } from '../api/client'
import { api } from '../api/endpoints'
import type { Group, InviteLink } from '../api/models'
import { Field, Form, Panel, ResourceState, Select } from './forms'
import { confirmAction, text, useResource } from './formState'
import { navigate } from './route'
import { OwnerDraws } from './Draws'
import { GroupWishlist } from './Wishlist'
import { GiftProgress } from './GiftProgress'
import { formatBudget, formatEventDate } from './display'

const uuidPattern = '[0-9a-fA-F]{8}(?:-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}'
const groupPath = (id: string) => `/account/groups/${id}`

function readInviteToken(value: string) {
    const token = value.startsWith('http')
        ? new URLSearchParams(value.split('?', 2)[1]).get('token') ?? ''
        : value
    if (!/^[A-Za-z0-9_-]{43}$/.test(token)) {
        throw new ApiError(400, undefined, 'Invalid invite link input')
    }
    return token
}

const loadInvitations = () => Promise.all([api.invitations('received'), api.invitations('sent')])

export function Groups({ groups }: { groups: ReturnType<typeof useResource<Group[]>> }) {
    const invitations = useResource(loadInvitations)
    const sentByGroup = new Map<string, { name: string; count: number }>()
    for (const invite of invitations.value?.[1] ?? []) {
        const count = (sentByGroup.get(invite.groupId)?.count ?? 0) + 1
        sentByGroup.set(invite.groupId, { name: invite.groupName, count })
    }
    return <>
        <Panel title="Мои группы">
            <div className="workspace__row">
                <a className="hero__button hero__button--primary" href="#/account/groups/create">Создать группу</a>
                <a className="hero__button hero__button--secondary" href="#/account/groups/join">Вступить</a>
            </div>
            <ResourceState resource={groups} />
            {groups.value && (groups.value.length ? <ul className="workspace__tile-grid">
                {groups.value.map((group) => <li key={group.id}>
                    <a className="workspace__tile" href={`#${groupPath(group.id)}`}>
                        <strong>{group.name}</strong>
                        <span>Вручение · {formatEventDate(group.partyDate)}</span>
                        <span>Бюджет · {formatBudget(group.budget)}</span>
                    </a>
                </li>)}
            </ul> : <div className="workspace__empty">
                <p>У вас пока нет групп. Создайте свой обмен или вступите по приглашению.</p>
            </div>)}
        </Panel>
        <Panel title="Приглашения">
            <ResourceState resource={invitations} />
            {invitations.value && <div className="workspace__columns">
                <div><h3>Входящие</h3>
                    {invitations.value[0].length === 0 && <p>Ожидающих приглашений нет.</p>}
                    <ul className="workspace__list">{invitations.value[0].map((invite) => <li key={invite.groupId}>
                        <strong>{invite.groupName}</strong>
                        <div className="workspace__row">
                            {(['approve', 'decline'] as const).map((action) => <Form key={action}
                                label={action === 'approve' ? 'Принять' : 'Отклонить'}
                                onSubmit={async () => {
                                    await api.answerInvitation(invite.groupId, action)
                                    invitations.reload()
                                    groups.reload()
                                }} />)}
                        </div>
                    </li>)}</ul>
                </div>
                <div><h3>Отправленные</h3>
                    {invitations.value[1].length === 0 && <p>Ожидающих приглашений нет.</p>}
                    <ul className="workspace__list">{Array.from(sentByGroup, ([id, { name, count }]) =>
                        <li key={id}>{name} · {count}</li>)}</ul>
                </div>
            </div>}
        </Panel>
    </>
}

export function CreateGroup({ changed }: { changed: () => void }) {
    return <Panel title="Новая группа">
        <a className="workspace__link" href="#/account/groups">← К списку групп</a>
        <Form label="Создать группу" onSubmit={async (data) => {
            await api.createGroup({ name: text(data, 'name'), budget: Number(text(data, 'budget')), partyDate: text(data, 'partyDate') })
            changed()
            navigate('/account/groups')
        }}>
            <Field label="Название" name="name" required maxLength={100} pattern=".*\S.*" />
            <Field label="Бюджет" name="budget" type="number" min={1} max={2147483647} step={1} required />
            <Field label="Дата вручения" name="partyDate" type="date" required />
        </Form>
    </Panel>
}

export function JoinGroup({ inviteToken, changed }: { inviteToken: string | null; changed: () => void }) {
    const [kind, setKind] = useState<'code' | 'token'>(inviteToken ? 'token' : 'code')
    return <Panel title="Вступление в группу">
        <a className="workspace__link" href="#/account/groups">← К списку групп</a>
        <Form label="Вступить" onSubmit={async (data) => {
            const value = text(data, 'invite')
            await api.join(kind, kind === 'token' ? readInviteToken(value) : value)
            changed()
            location.replace('#/account/groups')
        }}>
            <Select label="Способ приглашения" value={kind} onChange={(event) => setKind(event.currentTarget.value === 'token' ? 'token' : 'code')}>
                <option value="code">По коду</option>
                <option value="token">По ссылке</option>
            </Select>
            <Field key={kind} label={kind === 'code' ? 'Код приглашения' : 'Ссылка или токен приглашения'}
                name="invite" required inputMode={kind === 'code' ? 'numeric' : undefined}
                pattern={kind === 'code' ? '[0-9]{5}' : undefined}
                autoComplete="off" spellCheck={false} defaultValue={kind === 'token' ? inviteToken ?? '' : ''} />
        </Form>
    </Panel>
}

function Invite({ groupId }: { groupId: string }) {
    const [link, setLink] = useState<InviteLink>()
    const [copied, setCopied] = useState(false)
    const url = link && `${location.origin}${location.pathname}#/account/groups/join?${new URLSearchParams({ token: link.token })}`
    return <Panel title="Приглашение участников">
        <p className="text-muted">Отправьте участнику ссылку или код, чтобы он мог вступить в группу.</p>
        <div className="workspace__row">
            <Form tone="secondary" label="Показать последнюю ссылку" onSubmit={async () => { setLink(await api.inviteLink(groupId)); setCopied(false) }} />
            <Form label="Создать ссылку" onSubmit={async () => { setLink(await api.inviteLink(groupId, true)); setCopied(false) }} />
        </div>
        {url && link && <div className="workspace__stack">
            <p>Код приглашения <strong>{link.code}</strong></p>
            <Field label="Ссылка для участника" value={url} readOnly onFocus={(event) => event.currentTarget.select()} />
            {navigator.clipboard && <Form label="Скопировать ссылку" success="Ссылка скопирована."
                onSubmit={async () => { await navigator.clipboard.writeText(url); setCopied(true) }} />}
            {copied && <p className="text-muted">Отправьте ссылку участнику.</p>}
        </div>}
        <details className="workspace__details">
            <summary>Пригласить по ID пользователя</summary>
            <Form label="Пригласить по ID" reset success="Приглашение отправлено." onSubmit={async (data) => {
                await api.invite(groupId, text(data, 'userId'))
            }}>
                <Field label="ID пользователя из его профиля" name="userId" required pattern={uuidPattern} />
            </Form>
        </details>
    </Panel>
}

export function GroupDetails({ group, userId, changed, requestedSection }: {
    group: Group; userId: string; changed: () => void; requestedSection: string | null
}) {
    const load = useCallback(() => api.members(group.id), [group.id])
    const members = useResource(load)
    const isOwner = !members.error && Boolean(members.value?.some((member) => member.userId === userId && member.role === 'ADMIN'))
    const sections = [
        { id: 'overview', label: 'Обзор' },
        { id: 'members', label: 'Участники' },
        { id: 'draw', label: 'Жеребьёвка' },
        { id: 'wishlist', label: 'Мой вишлист' },
        ...(isOwner ? [{ id: 'stats', label: 'Статистика' }, { id: 'settings', label: 'Настройки' }] : []),
    ]
    const section = sections.find(({ id }) => id === requestedSection)?.id ?? 'overview'
    const overview = section === 'overview'
    const href = (id: string) => `#${groupPath(group.id)}${id === 'overview' ? '' : `?section=${id}`}`
    const activityHref = `#/account/activity?group=${group.id}`

    return <>
        <header className="workspace__group-heading">
            <a className="workspace__link" href="#/account/groups">← Мои группы</a>
            <div className="workspace__row workspace__between">
                <h1>{group.name}</h1>
                {members.value && !members.error && <span className="workspace__role">
                    {isOwner ? 'Организатор' : 'Участник'}
                </span>}
            </div>
            <dl className="workspace__facts">
                <div><dt>Дата вручения</dt><dd>{formatEventDate(group.partyDate)}</dd></div>
                <div><dt>Бюджет</dt><dd>{formatBudget(group.budget)}</dd></div>
                {members.value && <div><dt>Участников</dt><dd>{members.value.length}</dd></div>}
            </dl>
        </header>
        <nav className="workspace__section-nav" aria-label="Разделы группы">
            {sections.map(({ id, label }) =>
                <a key={id} href={href(id)} aria-current={section === id ? 'page' : undefined}>{label}</a>)}
        </nav>
        <ResourceState resource={members} />
        {overview && <ul className="workspace__tile-grid">
            <li><a className="workspace__tile" href={href(isOwner ? 'members' : 'wishlist')}>
                <strong>{isOwner ? 'Пригласить участников' : 'Мой вишлист'}</strong>
                <span>{isOwner ? 'Ссылка и код для вступления' : 'Добавить идеи для подарка'}</span>
            </a></li>
            <li><a className="workspace__tile" href={isOwner ? href('draw') : activityHref}>
                <strong>{isOwner ? 'Жеребьёвка' : 'Мой получатель и чаты'}</strong>
                <span>{isOwner ? 'Настроить исключения и распределить подарки' : 'Назначение появится после жеребьёвки'}</span>
            </a></li>
        </ul>}
        {isOwner && (overview || section === 'stats') &&
            <GiftProgress key={section} groupId={group.id} drawHref={href('draw')} overview={overview} />}
        {section === 'members' && <>
            {isOwner && <Invite groupId={group.id} />}
            <Panel title="Участники">
                {members.value && <ul className="workspace__list">{members.value.map((member) => <li key={member.id}>
                    <div className="workspace__row workspace__between">
                        <div>
                            <strong>{member.firstName} {member.lastName}</strong>
                            <p className="text-muted">{member.role === 'ADMIN' ? 'Организатор' : 'Участник'}
                                {member.userId === userId && ' · Вы'}</p>
                        </div>
                        <a className="workspace__link" href={`#${groupPath(group.id)}/members/${member.userId}`}>
                            Открыть профиль
                        </a>
                    </div>
                    {isOwner && member.userId !== userId && <details className="workspace__details">
                        <summary>Управление участником</summary>
                        <div className="workspace__row">
                            <Form tone="secondary" label="Назначить организатором" onSubmit={confirmAction('Передать этому участнику права организатора?', async () => {
                                await api.updateGroup(group.id, { owner_id: member.userId })
                                members.reload()
                                changed()
                            })} />
                            <Form tone="secondary" label="Удалить участника" onSubmit={confirmAction('Удалить участника из группы?', async () => {
                                await api.removeMember(group.id, member.id)
                                members.reload()
                            })} />
                        </div>
                    </details>}
                </li>)}</ul>}
            </Panel>
        </>}
        {section === 'draw' && members.value && !members.error && (isOwner
            ? <OwnerDraws groupId={group.id} members={members.value} />
            : <Panel title="Жеребьёвка">
                <a className="workspace__link" href={activityHref}>Мои назначения и чаты по группе</a>
            </Panel>)}
        {section === 'wishlist' && <GroupWishlist groupId={group.id} />}
        {section === 'settings' && isOwner && <Panel title="Настройки группы">
            <Form key={group.name} label="Сохранить название" onSubmit={async (data) => {
                await api.updateGroup(group.id, { name: text(data, 'name') })
                changed()
            }}>
                <Field label="Название" name="name" defaultValue={group.name} required maxLength={100} pattern=".*\S.*" />
            </Form>
            <details className="workspace__details">
                <summary>Удаление группы</summary>
                <Form tone="secondary" label="Удалить группу" onSubmit={confirmAction('Удалить группу и её данные?', async () => {
                    await api.deleteGroup(group.id)
                    changed()
                    navigate('/account/groups')
                })} />
            </details>
        </Panel>}
    </>
}
