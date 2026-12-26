import { useId, type ComponentProps, type ReactNode } from 'react'

type Props = { nom: string; erreur?: string; aide?: string } & (
  | ({ type?: 'zone' } & Omit<ComponentProps<'textarea'>, 'type'>)
  | ({ type: 'liste'; children: ReactNode } & Omit<ComponentProps<'select'>, 'type'>)
  | ({ type: 'text' | 'email' | 'password' | 'date' | 'url' } & Omit<ComponentProps<'input'>, 'type'>)
)

/** Un champ avec son étiquette, son aide et son erreur, reliés pour les lecteurs d'écran. */
export function Champ({ nom, erreur, aide, type, ...reste }: Props) {
  const id = useId()
  const commun = {
    id,
    'aria-invalid': erreur ? true : undefined,
    'aria-describedby': erreur || aide ? `${id}-aide` : undefined,
  }
  return (
    <div className="champ">
      <label htmlFor={id}>{nom}</label>
      {type === 'liste' ? (
        <select {...commun} {...(reste as ComponentProps<'select'>)} />
      ) : type === undefined || type === 'zone' ? (
        <textarea {...commun} {...(reste as ComponentProps<'textarea'>)} />
      ) : (
        <input {...commun} type={type} {...(reste as ComponentProps<'input'>)} />
      )}
      {(erreur || aide) && (
        <p id={`${id}-aide`} className={erreur ? 'erreur' : 'aide'}>
          {erreur ?? aide}
        </p>
      )}
    </div>
  )
}
