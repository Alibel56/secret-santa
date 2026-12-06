import { useEffect, useSyncExternalStore } from 'react'
import { session } from '../api/client'
import { api } from '../api/endpoints'
import type { CurrentProfile, Profile } from '../api/models'
import logo from '../assets/secretnik-logo.png'
import { Activity } from './Draws'
import AuthScreen from './AuthScreen'
import { CreateGroup, GroupDetails, Groups, JoinGroup } from './Groups'
import { Button, Field, Form, Panel, ResourceState } from './forms'
import { confirmAction, text, useResource } from './formState'
import { navigate } from './route'
import { MemberProfile, ProfileIdentity } from './MemberProfile'
import { MyGiftLists, UnwantedGifts } from './Wishlist'
import './Workspace.css'

const routes = [
    ['/account/groups', 'Группы'],
    ['/account/activity', 'Назначения и чаты'],
    ['/account/wishlist', 'Списки подарков'],
    ['/account/profile', 'Профиль'],
]

function ProfileScreen({ profile, reload }: { profile: CurrentProfile; reload: () => void }) {
    return <>
        <Panel title="Мой профиль">
            <ProfileIdentity profile={profile} />
            <Field label="Ваш ID для приглашений" value={profile.id} readOnly onFocus={(event) => event.currentTarget.select()} />
            <Form label="Сохранить профиль" onSubmit={async (data) => {
                const body: Partial<Profile> = {
                    firstName: text(data, 'firstName'),
                    lastName: text(data, 'lastName'),
                    avatar_url: text(data, 'avatar_url'),
                }
                const date = text(data, 'birthDate')
                if (date) body.birthDate = date
                await api.updateProfile(body)
                reload()
            }}>
                <Field label="Имя" name="firstName" defaultValue={profile.firstName} required pattern=".*\S.*" maxLength={255} />
                <Field label="Фамилия" name="lastName" defaultValue={profile.lastName} required pattern=".*\S.*" maxLength={255} />
                <Field label="Ссылка на аватар" name="avatar_url" type="url" defaultValue={profile.avatar_url ?? ''} maxLength={255} />
                <Field label="Дата рождения" name="birthDate" type="date" defaultValue={profile.birthDate ?? ''} required={Boolean(profile.birthDate)} />
            </Form>
            <Form label="Удалить профиль" onSubmit={confirmAction('Удалить аккаунт? Это действие нельзя отменить.', async () => {
                await api.deleteProfile()
                session.end()
                navigate('/login')
            })} />
        </Panel>
        <UnwantedGifts />
    </>
}

function Account({ path, query }: { path: string; query: URLSearchParams }) {
    const profile = useResource(api.currentProfile)
    const groups = useResource(api.groups)
    const [, groupId, memberId] = /^\/account\/groups\/([0-9a-f-]{36})(?:\/members\/([0-9a-f-]{36}))?$/i.exec(path) ?? []
    const isGroupPage = path === '/account' || path.startsWith('/account/groups')
    const activeGroup = groups.value?.find((group) => group.id === groupId)
    const groupNames = new Map(groups.value?.map((group) => [group.id, group.name]))

    return <>
        <h1>Личный кабинет</h1>
        <nav className="workspace__nav" aria-label="Личный кабинет">
            {routes.map(([url, label]) => <a key={url} href={`#${url}`}
                aria-current={path === url || (isGroupPage && url.endsWith('/groups')) ? 'page' : undefined}>{label}</a>)}
            <Button onClick={() => { session.end(); navigate('/login') }}>Выйти</Button>
        </nav>
        <ResourceState resource={profile} />
        {profile.value && <div className="workspace__stack">
            {(path === '/account' || path === '/account/groups') && <Groups groups={groups} />}
            {path === '/account/groups/create' && <CreateGroup changed={groups.reload} />}
            {path === '/account/groups/join' && <JoinGroup key={query.get('token')} inviteToken={query.get('token')} changed={groups.reload} />}
            {path === '/account/wishlist' && <>
                <ResourceState resource={groups} />
                {groups.value && <MyGiftLists groups={groups.value} />}
            </>}
            {path === '/account/profile' && <ProfileScreen profile={profile.value} reload={profile.reload} />}
            {path === '/account/activity' && <Activity key={query.toString()} groupId={query.get('group')} drawId={query.get('draw')} groupNames={groupNames} />}
            {groupId && <>
                <ResourceState resource={groups} />
                {activeGroup && (memberId
                    ? <MemberProfile key={memberId} group={activeGroup} userId={memberId} />
                    : <GroupDetails key={groupId} group={activeGroup} userId={profile.value.id} changed={groups.reload} />)}
                {!groups.pending && !groups.error && !activeGroup && <p>Группа не найдена или недоступна.</p>}
            </>}
            {!groupId && !['/account', '/account/groups', '/account/groups/create', '/account/groups/join', '/account/profile', '/account/activity', '/account/wishlist'].includes(path) &&
                <p>Страница не найдена.</p>}
        </div>}
    </>
}

export default function Workspace({ path, query }: { path: string; query: URLSearchParams }) {
    const active = useSyncExternalStore(session.subscribe, session.active)
    const privateRoute = path === '/account' || path.startsWith('/account/')
    const initialMode = path === '/register' ? 'register' : path === '/verify' ? 'verify' : 'login'
    useEffect(() => {
        window.scrollTo({ top: 0, behavior: 'instant' })
    }, [path])

    return <>
        <header className="header">
            <div className="header__container">
                <a href="#home" className="header__logo" aria-label="SECRETNIK — главная">
                    <img src={logo} alt="SECRETNIK" />
                </a>
                <a href="#home" className="header__start">На главную</a>
            </div>
        </header>
        <main className="workspace">
            {active ? <Account path={privateRoute ? path : '/account/groups'} query={query} /> :
                <AuthScreen key={path} initialMode={initialMode} privateRoute={privateRoute} />}
        </main>
    </>
}
