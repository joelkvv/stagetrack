import type { Session } from './types'

interface Props {
  session: Session | null
  page: 'offres' | 'suivi'
  fermer: () => void
}

export function Entete({ session, page, fermer }: Props) {
  return (
    <header className="barre-haut">
      <p className="marque">StageTrack</p>
      <nav aria-label="Pages">
        <a href="#offres" aria-current={page === 'offres' ? 'page' : undefined}>Trouver une offre</a>
        <a href="#suivi" aria-current={page === 'suivi' ? 'page' : undefined}>
          {session ? 'Mes candidatures' : 'Se connecter'}
        </a>
      </nav>
      {session && (
        <>
          <p className="personne">{session.demo ? 'Démonstration' : session.prenom}</p>
          <button className="lien" onClick={fermer}>{session.demo ? 'Quitter' : 'Se déconnecter'}</button>
        </>
      )}
    </header>
  )
}
