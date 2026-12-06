import { useCallback, useState } from 'react'
import { api } from '../api/endpoints'
import type { Group, InviteLink } from '../api/models'
import { Field, Form, Panel, ResourceState, Select } from './forms'
import { confirmAction, text, useResource } from './formState'
import { navigate } from './route'
import { OwnerDraws } from './Draws'
import { GroupWishlist } from './Wishlist'

const uuidPattern = '[0-9a-fA-F]{8}(?:-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}'
const groupPath = (id: string) => `/account/groups/${id}`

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
            {groups.value && (groups.value.length ? <ul className="workspace__list">
                {groups.value.map((group) => <li key={group.id}>
                    <a className="workspace__link" href={`#${groupPath(group.id)}`}>{group.name}</a>
                    <p className="text-muted">Бюджет {group.budget} · {group.partyDate}</p>
                </li>)}
            </ul> : <p>У вас пока нет групп.</p>)}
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
        <Form label="Вступить" onSubmit={async (data) => {
            await api.join(kind, text(data, 'invite'))
            changed()
            location.replace('#/account/groups')
        }}>
            <Select label="Способ приглашения" value={kind} onChange={(event) => setKind(event.currentTarget.value === 'token' ? 'token' : 'code')}>
                <option value="code">По коду</option>
                <option value="token">По токену из ссылки</option>
            </Select>
            <Field key={kind} label={kind === 'code' ? 'Код приглашения' : 'Токен приглашения'}
                name="invite" required inputMode={kind === 'code' ? 'numeric' : undefined}
                pattern={kind === 'code' ? '[0-9]{5}' : '[A-Za-z0-9_\\-]{43}'}
                autoComplete="off" spellCheck={false} defaultValue={kind === 'token' ? inviteToken ?? '' : ''} />
        </Form>
    </Panel>
}

function Invite({ groupId }: { groupId: string }) {
    const [link, setLink] = useState<InviteLink>()
    const [copied, setCopied] = useState(false)
    const url = link && `${location.origin}${location.pathname}#/account/groups/join?${new URLSearchParams({ token: link.token })}`
    return <Panel title="Приглашение участников">
        <Form label="Пригласить по ID" reset success="Приглашение отправлено." onSubmit={async (data) => {
            await api.invite(groupId, text(data, 'userId'))
        }}>
            <Field label="ID пользователя из его профиля" name="userId" required pattern={uuidPattern} />
        </Form>
        <div className="workspace__row">
            <Form label="Показать последнюю ссылку" onSubmit={async () => { setLink(await api.inviteLink(groupId)); setCopied(false) }} />
            <Form label="Создать ссылку" onSubmit={async () => { setLink(await api.inviteLink(groupId, true)); setCopied(false) }} />
        </div>
        {url && link && <div className="workspace__stack">
            <p>Код приглашения <strong>{link.code}</strong></p>
            <Field label="Ссылка для участника" value={url} readOnly onFocus={(event) => event.currentTarget.select()} />
            {navigator.clipboard && <Form label="Скопировать ссылку" success="Ссылка скопирована."
                onSubmit={async () => { await navigator.clipboard.writeText(url); setCopied(true) }} />}
            {copied && <p className="text-muted">Отправьте ссылку участнику.</p>}
        </div>}
    </Panel>
}

export function GroupDetails({ group, userId, changed }: { group: Group; userId: string; changed: () => void }) {
    const load = useCallback(() => api.members(group.id), [group.id])
    const members = useResource(load)
    const isOwner = members.value?.some((member) => member.userId === userId && member.role === 'ADMIN') ?? false

    return <>
        <Panel title={group.name}>
            <p>Бюджет <strong>{group.budget}</strong> · Дата вручения <strong>{group.partyDate}</strong></p>
            {isOwner && <div className="workspace__columns">
                <Form key={group.name} label="Сохранить название" onSubmit={async (data) => {
                    await api.updateGroup(group.id, { name: text(data, 'name') })
                    changed()
                }}>
                    <Field label="Название" name="name" defaultValue={group.name} required maxLength={100} pattern=".*\S.*" />
                </Form>
                <Form label="Удалить группу" onSubmit={confirmAction('Удалить группу и её данные?', async () => {
                    await api.deleteGroup(group.id)
                    changed()
                    navigate('/account/groups')
                })} />
            </div>}
        </Panel>
        <Panel title="Участники">
            <ResourceState resource={members} />
            {members.value && <ul className="workspace__list">{members.value.map((member) => <li key={member.id}>
                <div className="workspace__row">
                    <strong>{member.firstName} {member.lastName}</strong>
                    <span className="text-muted">{member.role === 'ADMIN' ? 'Организатор' : 'Участник'}</span>
                    <a className="workspace__link" href={`#${groupPath(group.id)}/members/${member.userId}`}>
                        Открыть профиль
                    </a>
                </div>
                {isOwner && member.userId !== userId && <div className="workspace__row">
                    <Form label="Назначить организатором" onSubmit={confirmAction('Передать этому участнику права организатора?', async () => {
                        await api.updateGroup(group.id, { owner_id: member.userId })
                        members.reload()
                        changed()
                    })} />
                    <Form label="Удалить участника" onSubmit={confirmAction('Удалить участника из группы?', async () => {
                        await api.removeMember(group.id, member.id)
                        members.reload()
                    })} />
                </div>}
            </li>)}</ul>}
        </Panel>
        {isOwner && <Invite groupId={group.id} />}
        {isOwner && members.value && <OwnerDraws groupId={group.id} members={members.value} />}
        {!isOwner && members.value && <Panel title="Жеребьёвка">
            <a className="workspace__link" href={`#/account/activity?group=${group.id}`}>Мои назначения и чаты по группе</a>
        </Panel>}
        <GroupWishlist groupId={group.id} />
    </>
}
