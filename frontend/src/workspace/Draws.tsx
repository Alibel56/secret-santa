import { useCallback, useState } from 'react'
import { ApiError } from '../api/client'
import { api } from '../api/endpoints'
import type { Assignment, Conversation, Exclusion, Member } from '../api/models'
import { Button, Form, Panel, ResourceState, Select } from './forms'
import { confirmAction, text, useResource } from './formState'
import { RecipientGiftLists } from './Wishlist'

function ReceiverProfile({ assignment }: { assignment: Assignment }) {
    return <p>Ваш получатель <a className="workspace__link"
        href={`#/account/groups/${assignment.groupId}/members/${assignment.receiverId}`}>
        {assignment.receiverFirstName} {assignment.receiverLastName}
    </a></p>
}

const drawStatuses = { CREATED: 'Создана', COMPLETED: 'Завершена', CANCELLED: 'Отменена' }
const giftStatuses = { WAITING: 'Ожидает покупки', PURCHASED: 'Подарок куплен', RECEIVED: 'Подарок получен' }

function formatTime(value: string) {
    return new Date(value).toLocaleString('ru-KZ', { dateStyle: 'medium', timeStyle: 'short' })
}

async function loadAssignment(drawId: string): Promise<Assignment | null> {
    try {
        return await api.assignment(drawId)
    } catch (error) {
        if (error instanceof ApiError && error.detail === 'Assignment not found for current user') return null
        throw error
    }
}

function AssignmentCard({ drawId }: { drawId: string }) {
    const load = useCallback(() => loadAssignment(drawId), [drawId])
    const assignment = useResource(load)
    return <div className="workspace__stack">
        <ResourceState resource={assignment} />
        {assignment.value === null && <p>У вас нет назначения в этой жеребьёвке.</p>}
        {assignment.value && <>
            <ReceiverProfile assignment={assignment.value} />
            <a className="workspace__link" href={`#/account/activity?draw=${drawId}`}>Чаты и статус подарка</a>
            <RecipientGiftLists drawId={drawId} />
        </>}
    </div>
}

function DrawDetails({ drawId, changed }: { drawId: string; changed: () => void }) {
    const loadDraw = useCallback(() => api.draw(drawId), [drawId])
    const loadProgress = useCallback(() => api.progress(drawId), [drawId])
    const draw = useResource(loadDraw)
    const progress = useResource(loadProgress)
    return <div className="workspace__stack">
        <ResourceState resource={draw} />
        <ResourceState resource={progress} />
        {draw.value && <p>{drawStatuses[draw.value.status]} · Участников {draw.value.participantsCount}</p>}
        {progress.value && <p>Ожидают покупки {progress.value.notPurchasedGifts} · Куплено {progress.value.purchasedGifts} ·
            Получено {progress.value.receivedGifts} · Прогресс {progress.value.progressPercentage}%</p>}
        {draw.value?.status === 'COMPLETED' && <AssignmentCard drawId={drawId} />}
        {draw.value && draw.value.status !== 'CANCELLED' && <Form label="Отменить жеребьёвку"
            onSubmit={confirmAction('Отменить жеребьёвку и удалить её назначения?', async () => {
                await api.cancelDraw(drawId)
                draw.reload()
                progress.reload()
                changed()
            })} />}
    </div>
}

export function OwnerDraws({ groupId, members }: { groupId: string; members: Member[] }) {
    const load = useCallback(() => api.groupDraws(groupId), [groupId])
    const draws = useResource(load)
    const [selected, setSelected] = useState<string>()
    const [exclusions, setExclusions] = useState<Exclusion[]>([])
    const [giverId, setGiverId] = useState('')
    const [receiverId, setReceiverId] = useState('')
    const names = new Map(members.map((member) => [member.userId, `${member.firstName} ${member.lastName}`]))
    const activeExclusions = exclusions.filter((pair) => names.has(pair.giverId) && names.has(pair.receiverId))
    const existing = (giver: string, receiver: string) =>
        activeExclusions.some((pair) => pair.giverId === giver && pair.receiverId === receiver)
    return <Panel title="Жеребьёвка">
        <ResourceState resource={draws} />
        {draws.value && (draws.value.length === 0 ? <p>Жеребьёвок пока нет.</p> : <ul className="workspace__list">
            {draws.value.map((draw) => <li key={draw.id}>
                <button type="button" className="workspace__link workspace__text-button"
                    aria-expanded={selected === draw.id}
                    onClick={() => setSelected(selected === draw.id ? undefined : draw.id)}>
                    {formatTime(draw.createdAt)} · {drawStatuses[draw.status]}
                </button>
                {selected === draw.id && <DrawDetails key={draw.id} drawId={draw.id} changed={draws.reload} />}
            </li>)}
        </ul>)}
        {members.length < 2 ? <p>Для жеребьёвки нужны хотя бы два участника.</p> : <>
            <h3>Исключения для новой жеребьёвки</h3>
            <p className="text-muted">Исключение запрещает дарителю получить выбранного участника. Для взаимного запрета отметьте оба направления.</p>
            <Form label="Добавить исключение" success="Исключение добавлено." reset onSubmit={async (data) => {
                const pair = { giverId, receiverId }
                const reverse = { giverId: receiverId, receiverId: giverId }
                const additions = data.has('bothDirections') ? [pair, reverse] : [pair]
                const newPairs = additions.filter((item) => !existing(item.giverId, item.receiverId))
                if (!names.has(giverId) || !names.has(receiverId) || giverId === receiverId || !newPairs.length) {
                    throw new ApiError(400, undefined, 'Choose a new draw exclusion')
                }
                setExclusions([...activeExclusions, ...newPairs])
                setGiverId('')
                setReceiverId('')
            }}>
                <div className="workspace__columns">
                    <Select label="Даритель" required value={giverId} onChange={(event) => {
                        setGiverId(event.currentTarget.value)
                        if (receiverId === event.currentTarget.value) setReceiverId('')
                    }}>
                        <option value="" disabled>Выберите участника</option>
                        {members.map((member) => <option key={member.userId} value={member.userId}>{names.get(member.userId)}</option>)}
                    </Select>
                    <Select label="Получатель" required value={receiverId} onChange={(event) => setReceiverId(event.currentTarget.value)}>
                        <option value="" disabled>Выберите участника</option>
                        {members.filter((member) => member.userId !== giverId).map((member) =>
                            <option key={member.userId} value={member.userId}>{names.get(member.userId)}</option>)}
                    </Select>
                </div>
                <label className="workspace__row"><input type="checkbox" name="bothDirections" /> Запретить в обоих направлениях</label>
            </Form>
            {activeExclusions.length !== exclusions.length &&
                <p role="status">Исключения с выбывшими участниками пропущены.</p>}
            {activeExclusions.length > 0 && <ul className="workspace__list">{activeExclusions.map((pair) =>
                <li key={`${pair.giverId}/${pair.receiverId}`} className="workspace__row">
                    <span>{names.get(pair.giverId)} → {names.get(pair.receiverId)}</span>
                    <Button onClick={() => setExclusions((current) => current.filter((item) => item !== pair))}>Убрать</Button>
                </li>)}</ul>}
        </>}
        {members.length >= 2 && <Form label="Провести жеребьёвку" onSubmit={confirmAction('Провести жеребьёвку для участников группы?', async () => {
            const draw = await api.startDraw(groupId, activeExclusions)
            setExclusions([])
            setSelected(draw.id)
            draws.reload()
        })} />}
    </Panel>
}

async function loadConversations() {
    const conversations: Conversation[] = []
    for (let page = 0; ; page += 1) {
        const result = await api.conversations(page)
        conversations.push(...result.content)
        if (result.last || result.content.length === 0) return conversations
    }
}

function Chat({ conversation, ownAssignmentId }: { conversation: Conversation; ownAssignmentId?: string }) {
    const [page, setPage] = useState(0)
    const [updatedGiftStatus, setGiftStatus] = useState<Conversation['giftStatus']>()
    const giftStatus = updatedGiftStatus ?? conversation.giftStatus
    const load = useCallback(() => api.messages(conversation.id, page), [conversation.id, page])
    const messages = useResource(load)
    const direction = ownAssignmentId ? conversation.drawAssignmentId === ownAssignmentId ? 'purchased' : 'received' : null

    return <div className="workspace__stack">
        {((direction === 'purchased' && giftStatus === 'WAITING') || (direction === 'received' && giftStatus === 'PURCHASED')) && <Form label={direction === 'purchased' ? 'Отметить подарок купленным' : 'Подтвердить получение подарка'}
            onSubmit={confirmAction('Обновить статус подарка?', async () => {
                const result = await api.gift(conversation.drawAssignmentId, direction)
                setGiftStatus(result.status)
            })} />}
        {giftStatus && <p role="status">{giftStatuses[giftStatus]}</p>}
        <div className="workspace__row">
            <h3>Сообщения</h3>
            <Button onClick={messages.reload}>Обновить</Button>
        </div>
        <ResourceState resource={messages} />
        {messages.value && <>
            {messages.value.content.length === 0 && <p>Сообщений пока нет.</p>}
            <ul className="workspace__list">{[...messages.value.content].reverse().map((message) =>
                <li key={message.id}>
                    <p className="text-muted">{message.ownMessage ? 'Вы' : 'Собеседник'} · {formatTime(message.createdAt)}</p>
                    <p className="workspace__message">{message.content}</p>
                </li>)}</ul>
            <div className="workspace__row">
                {!messages.value.first && <Button onClick={() => setPage((value) => Math.max(0, value - 1))}>Новые сообщения</Button>}
                {!messages.value.last && <Button onClick={() => setPage((value) => value + 1)}>Предыдущие сообщения</Button>}
            </div>
        </>}
        <Form label="Отправить" reset onSubmit={async (data) => {
            const content = text(data, 'content')
            if (!content) throw new ApiError(400)
            await api.sendMessage(conversation.id, content)
            setPage(0)
            messages.reload()
        }}>
            <label className="workspace__field"><span>Сообщение</span>
                <textarea name="content" rows={3} required maxLength={2000} /></label>
        </Form>
    </div>
}

function DrawActivity({ drawId, chats }: { drawId: string; chats: Conversation[] }) {
    const load = useCallback(() => loadAssignment(drawId), [drawId])
    const assignment = useResource(load)
    const [opened, setOpened] = useState<Conversation>()
    const myId = assignment.value?.assignmentId
    return <div className="workspace__stack">
        <ResourceState resource={assignment} />
        {assignment.value === null && <p>У вас нет исходящего назначения.</p>}
        {assignment.value && <div className="workspace__row">
            <ReceiverProfile assignment={assignment.value} />
            <Form label="Открыть чат с получателем" onSubmit={async () => {
                if (myId) setOpened(await api.conversation(myId))
                return false
            }} />
        </div>}
        {assignment.value && <RecipientGiftLists drawId={drawId} />}
        <div className="workspace__row">{chats.map((conversation, index) => <Button key={conversation.id}
            aria-pressed={opened?.id === conversation.id} onClick={() => setOpened(conversation)}>
            {myId ? (conversation.drawAssignmentId === myId ? 'Чат с получателем' : 'Чат с вашим Сантой') : `Открыть чат ${index + 1}`}
        </Button>)}</div>
        {opened && <Chat key={opened.id} conversation={chats.find((chat) => chat.id === opened.id) ?? opened} ownAssignmentId={myId} />}
    </div>
}

export function Activity({ groupId, drawId, groupNames }: {
    groupId: string | null; drawId: string | null; groupNames: Map<string, string>
}) {
    const conversations = useResource(loadConversations)
    const [selectedDraw, setSelectedDraw] = useState(drawId)
    const byDraw = new Map<string, Conversation[]>()
    for (const chat of conversations.value ?? []) {
        if ((groupId && chat.groupId !== groupId) || (drawId && chat.drawId !== drawId)) continue
        const entry = byDraw.get(chat.drawId) ?? []
        entry.push(chat)
        byDraw.set(chat.drawId, entry)
    }
    return <Panel title="Мои назначения и чаты">
        <div className="workspace__row">
            <Button onClick={conversations.reload}>Обновить список</Button>
            {(groupId || drawId) && <a className="workspace__link" href="#/account/activity">Все жеребьёвки</a>}
        </div>
        <ResourceState resource={conversations} />
        {conversations.value && !byDraw.size && <p>Пока нет назначений или чатов.</p>}
        <ul className="workspace__list">{Array.from(byDraw, ([id, chats]) => <li key={id}>
            <button type="button" className="workspace__link workspace__text-button" aria-expanded={selectedDraw === id}
                onClick={() => setSelectedDraw(selectedDraw === id ? null : id)}>
                {groupNames.get(chats[0].groupId) || 'Жеребьёвка'} · {formatTime(chats[0].createdAt)}
            </button>
            {selectedDraw === id && <DrawActivity drawId={id} chats={chats} />}
        </li>)}</ul>
    </Panel>
}
