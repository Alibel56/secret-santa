import { useCallback, useState } from 'react'
import { api } from '../api/endpoints'
import { Button, Panel, ResourceState, Select } from './forms'
import { useResource } from './formState'
import { formatTime } from './display'

const numberFormat = new Intl.NumberFormat('ru-KZ', { maximumFractionDigits: 2 })

function ProgressSummary({ drawId, refreshDraws, drawsPending }: {
    drawId: string; refreshDraws: () => void; drawsPending: boolean
}) {
    const load = useCallback(() => api.progress(drawId), [drawId])
    const stats = useResource(load)
    const progress = stats.value

    return <div className="workspace__stack">
        <ResourceState resource={stats} />
        {progress && !stats.error && <>
            <dl className="workspace__metrics" aria-label="Статусы подарков">
                <div><dt>Всего подарков</dt><dd>{progress.totalParticipants}</dd></div>
                <div><dt>Ожидают покупки</dt><dd>{progress.notPurchasedGifts}</dd></div>
                <div><dt>Куплены, ждут вручения</dt><dd>{progress.purchasedGifts}</dd></div>
                <div><dt>Получены</dt><dd>{progress.receivedGifts}</dd></div>
            </dl>
            {progress.totalParticipants > 0 && <label className="workspace__progress">
                <span>Куплено или вручено <strong>{numberFormat.format(progress.progressPercentage)}%</strong></span>
                <progress value={progress.progressPercentage} max={100} />
            </label>}
        </>}
        <div className="workspace__row">
            <Button onClick={() => { stats.reload(); refreshDraws() }} disabled={stats.pending || drawsPending}>
                Обновить статистику
            </Button>
        </div>
    </div>
}

export function GiftProgress({ groupId, drawHref, overview = false }: {
    groupId: string; drawHref: string; overview?: boolean
}) {
    const load = useCallback(() => api.groupDraws(groupId), [groupId])
    const draws = useResource(load)
    const [selectedId, setSelectedId] = useState('')
    const completed = (draws.value ?? []).filter((draw) => draw.status === 'COMPLETED')
    const selected = completed.find((draw) => draw.id === selectedId) ?? completed[0]

    return <Panel title="Статистика подарков">
        <ResourceState resource={draws} />
        {!draws.pending && !draws.error && !selected && <div className="workspace__empty">
            <p>Статистика появится после жеребьёвки.</p>
            <a className="workspace__link" href={drawHref}>Перейти к жеребьёвке</a>
        </div>}
        {selected && !draws.error && <>
            {!overview && <div className="workspace__row workspace__between">
                <Select label="Жеребьёвка" value={selected.id} onChange={(event) => setSelectedId(event.currentTarget.value)}>
                    {completed.map((draw) => <option key={draw.id} value={draw.id}>{formatTime(draw.createdAt)}</option>)}
                </Select>
            </div>}
            {overview && <p className="text-muted">Последняя жеребьёвка · {formatTime(selected.createdAt)}</p>}
            <ProgressSummary key={selected.id} drawId={selected.id} refreshDraws={draws.reload} drawsPending={draws.pending} />
        </>}
    </Panel>
}
