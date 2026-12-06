import { request } from './client'
import type {
    Assignment, Conversation, CurrentProfile, Draw, Exclusion, Gift, Group, Invitation,
    InviteLink, Member, Message, Page, Profile, Progress, RecipientPreferences, Registration, Tokens, Unwanted,
    Wishlist, Item,
} from './models'

const groups = '/api/groups'
const draws = '/api/draws'
const wishes = '/api/wishlists'
const unwanted = '/api/v1/unwanted-objects'
const profile = '/users/profile'
const chats = '/api/chats'
// These three existing routes have an unused {groupId} segment.
const unscoped = `${groups}/00000000-0000-0000-0000-000000000000`

export const auth = {
    login: (body: { email: string; password: string }) =>
        request<Tokens>('/auth/login', { method: 'POST', body, public: true }),
    register: (body: { firstName: string; lastName: string; email: string; password: string }) =>
        request<Registration>('/auth/register', { method: 'POST', body, public: true }),
    verify: (body: { email: string; token: string; password: string }) =>
        request<void>('/auth/verify-email', { method: 'POST', body, public: true }),
    resend: (email: string) =>
        request<void>('/auth/resend-verification', { method: 'POST', body: { email }, public: true }),
}

export const api = {
    currentProfile: () => request<CurrentProfile>(profile),
    profile: (id: string) => request<Profile>(`${profile}/${id}`),
    updateProfile: (body: Partial<Profile>) => request<void>(profile, { method: 'PATCH', body }),
    deleteProfile: () => request<void>(profile, { method: 'DELETE' }),
    groups: () => request<Group[]>(`${groups}/my`),
    createGroup: (body: { name: string; budget: number; partyDate: string }) =>
        request<void>(groups, { method: 'POST', body }),
    updateGroup: (id: string, body: { name?: string; owner_id?: string }) =>
        request<void>(`${groups}/${id}`, { method: 'PUT', body }),
    deleteGroup: (id: string) => request<void>(`${groups}/${id}`, { method: 'DELETE' }),
    members: (id: string) => request<Member[]>(`${groups}/${id}/members`),
    removeMember: (groupId: string, id: string) =>
        request<void>(`${groups}/${groupId}/members/${id}`, { method: 'DELETE' }),
    invite: (groupId: string, userId: string) =>
        request<void>(`${groups}/${groupId}/invitations/${userId}`, { method: 'POST' }),
    invitations: (direction: 'sent' | 'received') =>
        request<Invitation[]>(`${unscoped}/invitations/${direction}`),
    answerInvitation: (groupId: string, action: 'approve' | 'decline') =>
        request<void>(`${groups}/${groupId}/invitations/${action}`, { method: 'POST' }),
    inviteLink: (id: string, create = false) =>
        request<InviteLink>(`${groups}/${id}/invite-link`, create ? { method: 'POST' } : {}),
    join: (kind: 'code' | 'token', value: string) =>
        request<void>(`${unscoped}/invite-link/join/${kind}?${new URLSearchParams({ [kind]: value })}`, { method: 'POST' }),
    groupDraws: (id: string) => request<Draw[]>(`${draws}/group/${id}`),
    draw: (id: string) => request<Draw>(`${draws}/${id}`),
    startDraw: (groupId: string, exclusions: Exclusion[]) =>
        request<Draw>(draws, { method: 'POST', body: { groupId, exclusions } }),
    cancelDraw: (id: string) => request<void>(`${draws}/${id}`, { method: 'DELETE' }),
    assignment: (id: string) => request<Assignment>(`${draws}/${id}/my-assignment`),
    progress: (id: string) => request<Progress>(`${draws}/${id}/progress`),
    gift: (id: string, action: 'purchased' | 'received') =>
        request<Gift>(`${draws}/assignments/${id}/${action}`, { method: 'PATCH' }),
    conversations: (page: number) => request<Page<Conversation>>(`${chats}?page=${page}`),
    conversation: (id: string) => request<Conversation>(`${chats}/${id}`),
    messages: (id: string, page: number) =>
        request<Page<Message>>(`${chats}/${id}/messages?page=${page}`),
    sendMessage: (id: string, content: string) =>
        request<Message>(`${chats}/${id}/messages`, { method: 'POST', body: { content } }),
    wishlists: () => request<Wishlist[]>(wishes),
    recipientPreferences: (drawId: string) =>
        request<RecipientPreferences>(`${wishes}/for-my-assignment/${drawId}`),
    wishlist: (id: string) => request<Wishlist>(`${wishes}/${id}`),
    createWishlist: (groupId: string) => request<Wishlist>(wishes, { method: 'POST', body: { groupId } }),
    deleteWishlist: (id: string) => request<void>(`${wishes}/${id}`, { method: 'DELETE' }),
    addItem: (id: string, productUrl: string) =>
        request<Item>(`${wishes}/${id}/items`, { method: 'POST', body: { productUrl } }),
    updateItem: (id: string, productUrl: string) =>
        request<Item>(`${wishes}/items/${id}`, { method: 'PUT', body: { productUrl } }),
    deleteItem: (id: string) => request<void>(`${wishes}/items/${id}`, { method: 'DELETE' }),
    unwanted: () => request<Unwanted[]>(unwanted),
    unwantedItem: (id: string) => request<Unwanted>(`${unwanted}/${id}`),
    createUnwanted: (body: Omit<Unwanted, 'id'>) =>
        request<Unwanted>(unwanted, { method: 'POST', body }),
    updateUnwanted: (id: string, body: Omit<Unwanted, 'id'>) =>
        request<Unwanted>(`${unwanted}/${id}`, { method: 'PATCH', body }),
    deleteUnwanted: (id: string) => request<void>(`${unwanted}/${id}`, { method: 'DELETE' }),
}
