import { useState } from 'react'
import { auth } from '../api/endpoints'
import { session } from '../api/client'
import { navigate } from './route'
import { Button, Field, Form } from './forms'
import { asPassword, text } from './formState'

type Mode = 'login' | 'register' | 'verify' | 'resend'

export default function AuthScreen({ initialMode, privateRoute }: { initialMode: Mode; privateRoute: boolean }) {
    const [mode, setMode] = useState(initialMode)
    const [email, setEmail] = useState('')
    const [notice, setNotice] = useState('')
    const headings: Record<Mode, string> = {
        login: 'Вход', register: 'Регистрация', verify: 'Подтверждение почты', resend: 'Новый код подтверждения',
    }
    const changeMode = (next: Mode) => {
        setNotice('')
        setMode(next)
    }
    return (
        <div className="workspace__auth workspace__panel">
            <h1>{headings[mode]}</h1>
            {notice && <p role="status">{notice}</p>}
            <Form key={mode} label={mode === 'login' ? 'Войти' : mode === 'register' ? 'Зарегистрироваться' : mode === 'verify' ? 'Подтвердить' : 'Запросить код'}
                onSubmit={async (data) => {
                    const nextEmail = text(data, 'email')
                    const password = asPassword(data)
                    setEmail(nextEmail)
                    if (mode === 'login') {
                        session.start(await auth.login({ email: nextEmail, password }))
                        if (!privateRoute) navigate('/account/groups')
                    } else if (mode === 'register') {
                        const result = await auth.register({
                            firstName: text(data, 'firstName'), lastName: text(data, 'lastName'), email: nextEmail, password,
                        })
                        setMode(result.emailVerificationRequired ? 'verify' : 'login')
                        setNotice(result.emailVerificationRequired
                            ? 'Введите одноразовый код из письма и пароль от аккаунта.'
                            : 'Аккаунт создан. Теперь можно войти.')
                    } else if (mode === 'verify') {
                        await auth.verify({ email: nextEmail, password, token: text(data, 'token') })
                        setMode('login')
                        setNotice('Почта подтверждена. Теперь можно войти.')
                    } else {
                        await auth.resend(nextEmail)
                        setMode('verify')
                        setNotice('Если аккаунт ожидает подтверждения, проверьте почту. Повторная отправка доступна через минуту.')
                    }
                }}>
                {mode === 'register' && <>
                    <Field label="Имя" name="firstName" autoComplete="given-name" required pattern=".*\S.*" maxLength={255} />
                    <Field label="Фамилия" name="lastName" autoComplete="family-name" required pattern=".*\S.*" maxLength={255} />
                </>}
                <Field label="Электронная почта" type="email" name="email" required defaultValue={email}
                    onChange={(event) => setEmail(event.currentTarget.value)} autoComplete="email" maxLength={254} />
                {mode === 'verify' && <Field label="Одноразовый код из письма" name="token" required
                    autoComplete="one-time-code" spellCheck={false} pattern={'[A-Za-z0-9_\\-]{43}'} />}
                {mode !== 'resend' && <Field label="Пароль" type="password" name="password" required
                    autoComplete={mode === 'register' ? 'new-password' : 'current-password'}
                    minLength={mode === 'register' ? 8 : undefined}
                    maxLength={mode === 'login' ? undefined : 20}
                    pattern={mode === 'register' ? '(?=.*[A-Za-z])(?=.*[0-9]).+' : undefined} />}
                {mode === 'register' && <p className="text-muted">От 8 до 20 символов, включая латинскую букву и цифру.</p>}
            </Form>
            <div className="workspace__row">
                {mode !== 'login' && <Button onClick={() => changeMode('login')}>Войти</Button>}
                {mode !== 'register' && <Button onClick={() => changeMode('register')}>Регистрация</Button>}
                {mode !== 'verify' && <Button onClick={() => changeMode('verify')}>Подтвердить почту</Button>}
                {mode === 'verify' && <Button onClick={() => changeMode('resend')}>Запросить новый код</Button>}
            </div>
        </div>
    )
}
