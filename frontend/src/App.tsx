import { useCallback, useEffect, useState } from 'react'
import { lireCriteres } from './adresse'
import { garderSession, lireSession } from './api'
import { Connexion } from './Connexion'
import { Entete } from './Entete'
import { Offres } from './Offres'
import { Suivi } from './Suivi'
import type { Offre, Saisie, Session } from './types'

/** Prépare une candidature à partir d'une offre, dans les limites acceptées par l'API. */
function brouillonDepuis(offre: Offre): Partial<Saisie> {
  return {
    entreprise: offre.entreprise?.slice(0, 120) ?? '',
    poste: offre.titre.slice(0, 160),
    lieu: offre.lieu?.slice(0, 120) ?? null,
    lien: offre.lien.length <= 500 ? offre.lien : null,
  }
}

export function App() {
  const [hash, setHash] = useState(location.hash)
  const [session, setSession] = useState(lireSession)
  const [message, setMessage] = useState('')
  const [brouillon, setBrouillon] = useState<Partial<Saisie> | null>(null)

  useEffect(() => {
    const suivre = () => setHash(location.hash)
    addEventListener('hashchange', suivre)
    return () => removeEventListener('hashchange', suivre)
  }, [])

  const ouvrir = useCallback((nouvelle: Session) => {
    garderSession(nouvelle)
    setMessage('')
    setSession(nouvelle)
  }, [])

  const fermer = useCallback((raison = '') => {
    garderSession(null)
    setBrouillon(null)
    setMessage(raison)
    setSession(null)
  }, [])

  const oublierBrouillon = useCallback(() => setBrouillon(null), [])

  function suivreOffre(offre: Offre) {
    setBrouillon(brouillonDepuis(offre))
    setMessage(session ? '' : 'Connectez-vous ou essayez sans compte pour suivre cette offre.')
    location.hash = 'suivi'
  }

  const criteres = lireCriteres(hash)

  return (
    <>
      <Entete session={session} page={criteres ? 'offres' : 'suivi'} fermer={() => fermer()} />
      {criteres ? (
        <Offres criteres={criteres} suivre={suivreOffre} />
      ) : session ? (
        <Suivi fermer={fermer} brouillon={brouillon} oublierBrouillon={oublierBrouillon} />
      ) : (
        <Connexion ouvrir={ouvrir} message={message} />
      )}
    </>
  )
}
