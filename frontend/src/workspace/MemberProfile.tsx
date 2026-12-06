import { useCallback, useState } from 'react'
import { ApiError } from '../api/client'
import { api } from '../api/endpoints'
import type { Group, Profile } from '../api/models'
import { Panel, ResourceState } from './forms'
import { useResource } from './formState'
import { safeUrl } from './safeUrl'

function Avatar({ src, initials, name }: { src: string | undefined; initials: string; name: string }) {
    const [failed, setFailed] = useState(false)
    return src && !failed
        ? <img className="workspace__avatar" src={src} alt={`Аватар: ${name}`} referrerPolicy="no-referrer"
            onError={() => setFailed(true)} />
        : <span className="workspace__avatar" role="img" aria-label={`Аватар: ${name}`}>{initials}</span>
}

export function ProfileIdentity({ profile }: { profile: Profile }) {
    const src = safeUrl(profile.avatar_url)
    const name = `${profile.firstName} ${profile.lastName}`.trim()
    const initials = [profile.firstName, profile.lastName].map((part) => Array.from(part.trim())[0] ?? '').join('').toUpperCase()
    return <div className="workspace__row">
        <Avatar key={src ?? ''} src={src} name={name} initials={initials} />
        <h3>{name}</h3>
    </div>
}

export function MemberProfile({ group, userId }: { group: Group; userId: string }) {
    const load = useCallback(async () => {
        const members = await api.members(group.id)
        const member = members.find((candidate) => candidate.userId === userId)
        if (!member) throw new ApiError(404)
        return { member, profile: await api.profile(userId) }
    }, [group.id, userId])
    const data = useResource(load)
    return <Panel title="Профиль участника">
        <a className="workspace__link" href={`#/account/groups/${group.id}?section=members`}>Назад в группу «{group.name}»</a>
        <ResourceState resource={data} />
        {data.value && <>
            <ProfileIdentity profile={data.value.profile} />
            <p className="text-muted">{data.value.member.role === 'ADMIN' ? 'Организатор' : 'Участник'}</p>
        </>}
    </Panel>
}
