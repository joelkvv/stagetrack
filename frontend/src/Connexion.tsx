import { useState, type FormEvent } from 'react'
import { api, ErreurApi } from './api'
import { Champ } from './Champ'
import type { Session } from './types'

export function Connexion({ ouvrir, message }: { ouvrir: (s: Session) => void; message: string }) {
  const [inscription, setInscription] = useState(false)
  const [occupe, setOccupe] = useState(false)
  const [erreur, setErreur] = useState<ErreurApi | null>(null)

  async function lancer(action: () => Promise<Session>) {
    setOccupe(true)
    setErreur(null)
    try {
      ouvrir(await action())
    } catch (e) {
      setErreur(e as ErreurApi)
      setOccupe(false)
    }
  }

  function envoyer(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    const f = new FormData(e.currentTarget)
    const lire = (nom: string) => String(f.get(nom) ?? '')
    lancer(() =>
      inscription
        ? api.inscrire(lire('prenom'), lire('email'), lire('motDePasse'))
        : api.connecter(lire('email'), lire('motDePasse')),
    )
  }

  const champs = erreur?.champs ?? {}

  return (
    <main className="accueil">
      <section className="presentation">
        <h1>Sachez qui relancer aujourd’hui.</h1>
        <p>Notez vos candidatures de stage, suivez les réponses et recevez un rappel au bon moment.</p>
        <button className="secondaire" disabled={occupe} onClick={() => lancer(api.demo)}>
          Essayer sans compte
        </button>
        <p className="aide">Des exemples sont déjà remplis. Cet espace est effacé après 24 heures.</p>
      </section>

      <form className="carte" onSubmit={envoyer} noValidate>
        <h2>{inscription ? 'Créer un compte' : 'Se connecter'}</h2>
        {message && !erreur && <p className="info" role="status">{message}</p>}
        {erreur && <p className="alerte" role="alert">{erreur.message}</p>}
        {inscription && (
          <Champ nom="Prénom" type="text" name="prenom" autoComplete="given-name" erreur={champs.prenom} />
        )}
        <Champ nom="E-mail" type="email" name="email" autoComplete="email" erreur={champs.email} />
        <Champ
          nom="Mot de passe"
          type="password"
          name="motDePasse"
          autoComplete={inscription ? 'new-password' : 'current-password'}
          aide={inscription ? '8 caractères minimum' : undefined}
          erreur={champs.motDePasse}
        />
        <button className="principal" disabled={occupe}>
          {inscription ? 'Créer mon compte' : 'Se connecter'}
        </button>
        <button
          type="button"
          className="lien"
          onClick={() => {
            setInscription(!inscription)
            setErreur(null)
          }}
        >
          {inscription ? 'J’ai déjà un compte' : 'Créer un compte'}
        </button>
      </form>
    </main>
  )
}
