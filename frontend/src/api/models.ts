export type Tokens = { token: string; refreshToken: string }
export type Registration = { userId: string; emailVerificationRequired: boolean }
export type Profile = {
    firstName: string
    lastName: string
    avatar_url: string | null
    birthDate: string | null
}
export type CurrentProfile = Profile & { id: string }
export type Group = {
    id: string
    name: string
    budget: number
    partyDate: string
    owner: Profile
}
export type Member = {
    id: string
    userId: string
    groupName: string
    firstName: string
    lastName: string
    role: 'ADMIN' | 'PLAYER'
}
export type Invitation = { groupId: string; groupName: string; status: 'PENDING' | 'APPROVED' | 'DECLINED' }
export type InviteLink = { token: string; code: string }
export type Draw = {
    id: string
    groupId: string
    groupName: string
    status: 'CREATED' | 'COMPLETED' | 'CANCELLED'
    participantsCount: number
    createdAt: string
    completedAt: string | null
}
export type Exclusion = { giverId: string; receiverId: string }
export type Assignment = {
    drawId: string
    groupId: string
    assignmentId: string
    receiverId: string
    receiverFirstName: string
    receiverLastName: string
    receiverAvatarUrl: string | null
}
export type Progress = {
    totalParticipants: number
    purchasedGifts: number
    receivedGifts: number
    notPurchasedGifts: number
    progressPercentage: number
}
export type Gift = {
    assignmentId: string
    status: 'WAITING' | 'PURCHASED' | 'RECEIVED'
    purchasedAt: string | null
    receivedAt: string | null
}
export type Conversation = {
    id: string
    drawAssignmentId: string
    drawId: string
    groupId: string
    createdAt: string
    updatedAt: string | null
    giftStatus: Gift['status']
}
export type Message = { id: string; ownMessage: boolean; content: string; createdAt: string }
export type Page<T> = { content: T[]; first: boolean; last: boolean }
export type Item = {
    id: string
    title: string
    description: string | null
    productUrl: string
    imageUrl: string | null
    price: number | null
    currency: string | null
}
export type Wishlist = { id: string; groupId: string; items: Item[] }
export type Unwanted = { id: string; name: string; comment: string | null }
export type RecipientPreferences = { items: Item[]; unwanted: Unwanted[] }
