import { useCallback, useState } from 'react'
import { api } from '../api/endpoints'
import type { Group, Item, Unwanted } from '../api/models'
import { Button, Field, Form, Panel, ResourceState, Select } from './forms'
import { confirmAction, text, useResource } from './formState'
import { safeUrl } from './safeUrl'

function ProductLink({ initialUrl, label, save }: {
    initialUrl?: string; label: string; save: (url: string) => Promise<void>
}) {
    return <Form label={label} reset={!initialUrl} onSubmit={async (data) => {
        await save(text(data, 'url'))
    }}>
        <Field label="Ссылка на товар Kaspi" name="url" type="url" required defaultValue={initialUrl} maxLength={2048} />
    </Form>
}

function ProductSummary({ item }: { item: Item }) {
    const url = safeUrl(item.productUrl)
    const image = safeUrl(item.imageUrl)
    return <>
        {image && <img className="workspace__product-image" src={image} alt="" loading="lazy" referrerPolicy="no-referrer" />}
        {url ? <a className="workspace__link" href={url} target="_blank" rel="noopener noreferrer">{item.title}</a> : <strong>{item.title}</strong>}
        {item.price !== null && <p>{item.price} {item.currency}</p>}
        {item.description && <p className="text-muted">{item.description}</p>}
    </>
}

function Product({ item, reload }: { item: Item; reload: () => void }) {
    const [editing, setEditing] = useState(false)
    return <li>
        <ProductSummary item={item} />
        <div className="workspace__row">
            <Button aria-expanded={editing} onClick={() => setEditing((value) => !value)}>Изменить ссылку</Button>
            <Form label="Удалить товар" onSubmit={confirmAction('Удалить товар из списка?', async () => {
                await api.deleteItem(item.id)
                reload()
            })} />
        </div>
        {editing && <ProductLink initialUrl={item.productUrl} label="Сохранить ссылку" save={async (value) => {
            await api.updateItem(item.id, value)
            setEditing(false)
            reload()
        }} />}
    </li>
}

function WishlistDetails({ id, onDeleted }: { id: string; onDeleted: () => void }) {
    const load = useCallback(() => api.wishlist(id), [id])
    const wishlist = useResource(load)
    return <>
        <ResourceState resource={wishlist} />
        {wishlist.value && <>
            {wishlist.value.items.length === 0 && <p>В списке ещё нет товаров.</p>}
            <ul className="workspace__list">{wishlist.value.items.map((item) =>
                <Product key={item.id} item={item} reload={wishlist.reload} />)}</ul>
            <ProductLink label="Добавить товар" save={async (url) => {
                await api.addItem(id, url)
                wishlist.reload()
            }} />
            <Form label="Удалить список желаний" onSubmit={confirmAction('Удалить список желаний со всеми товарами?', async () => {
                await api.deleteWishlist(id)
                onDeleted()
            })} />
        </>}
    </>
}

export function GroupWishlist({ groupId }: { groupId: string }) {
    const wishlists = useResource(api.wishlists)
    const wishlist = wishlists.value?.find((item) => item.groupId === groupId)
    return <Panel title="Мой список желаний">
        <ResourceState resource={wishlists} />
        {wishlist && <WishlistDetails key={wishlist.id} id={wishlist.id} onDeleted={wishlists.reload} />}
        {!wishlists.pending && !wishlists.error && !wishlist && <>
            <p>В этой группе у вас ещё нет списка желаний.</p>
            <Form label="Создать список" onSubmit={async () => {
                await api.createWishlist(groupId)
                wishlists.reload()
            }} />
        </>}
    </Panel>
}

function UnwantedForm({ item, save }: { item?: Unwanted; save: (body: Omit<Unwanted, 'id'>) => Promise<void> }) {
    return <Form label={item ? 'Сохранить' : 'Добавить'} reset={!item} onSubmit={async (data) => {
        await save({ name: text(data, 'name'), comment: text(data, 'comment') })
    }}>
        <Field label="Нежелательный подарок" name="name" defaultValue={item?.name} maxLength={255} required pattern=".*\S.*" />
        <Field label="Комментарий" name="comment" defaultValue={item?.comment ?? ''} maxLength={1000} />
    </Form>
}

function EditUnwanted({ id, reload, close }: { id: string; reload: () => void; close: () => void }) {
    const load = useCallback(() => api.unwantedItem(id), [id])
    const item = useResource(load)
    return <>
        <ResourceState resource={item} />
        {item.value && <UnwantedForm item={item.value} save={async (body) => {
            await api.updateUnwanted(id, body)
            reload()
            close()
        }} />}
    </>
}

export function UnwantedGifts() {
    const items = useResource(api.unwanted)
    const [editing, setEditing] = useState<string>()
    return <Panel title="Нежелательные подарки">
        <ResourceState resource={items} />
        {items.value && !items.value.length && <p>Список пока пуст.</p>}
        <ul className="workspace__list">{items.value?.map((item) => <li key={item.id}>
            <p><strong>{item.name}</strong></p>
            {item.comment && <p className="text-muted">{item.comment}</p>}
            <div className="workspace__row">
                <Button aria-expanded={editing === item.id} onClick={() => setEditing(editing === item.id ? undefined : item.id)}>Редактировать</Button>
                <Form label="Удалить" onSubmit={confirmAction('Удалить этот пункт?', async () => {
                    await api.deleteUnwanted(item.id)
                    items.reload()
                })} />
            </div>
            {editing === item.id && <EditUnwanted id={item.id} reload={items.reload} close={() => setEditing(undefined)} />}
        </li>)}</ul>
        <UnwantedForm save={async (body) => {
            await api.createUnwanted(body)
            items.reload()
        }} />
    </Panel>
}

export function MyGiftLists({ groups }: { groups: Group[] }) {
    const [selectedId, setSelectedId] = useState<string>()
    const selected = groups.find((group) => group.id === selectedId) ?? groups[0]
    return <>
        <Panel title="Списки желаний">
            {selected ? <Select label="Группа" value={selected.id} onChange={(event) => setSelectedId(event.currentTarget.value)}>
                {groups.map((group) => <option key={group.id} value={group.id}>{group.name}</option>)}
            </Select> : <p>Вступите в группу, чтобы создать список желаний.</p>}
        </Panel>
        {selected && <GroupWishlist key={selected.id} groupId={selected.id} />}
        <UnwantedGifts />
    </>
}

export function RecipientGiftLists({ drawId }: { drawId: string }) {
    const load = useCallback(() => api.recipientPreferences(drawId), [drawId])
    const preferences = useResource(load)
    return <div className="workspace__columns">
        <ResourceState resource={preferences} />
        {preferences.value && <>
            <Panel title="Список желаний получателя">
                {!preferences.value.items.length && <p>Получатель пока не добавил товары в этой группе.</p>}
                <ul className="workspace__list">{preferences.value.items.map((item) =>
                    <li key={item.id}><ProductSummary item={item} /></li>)}</ul>
            </Panel>
            <Panel title="Нежелательные подарки получателя">
                {!preferences.value.unwanted.length && <p>Получатель пока не указал нежелательные подарки.</p>}
                <ul className="workspace__list">{preferences.value.unwanted.map((item) =>
                    <li key={item.id}><strong>{item.name}</strong>
                        {item.comment && <p className="text-muted">{item.comment}</p>}</li>)}</ul>
            </Panel>
        </>}
    </div>
}
