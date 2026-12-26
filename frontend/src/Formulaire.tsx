import { useEffect, useRef, useState, type FormEvent } from 'react'
import { api, ErreurApi } from './api'
import { Champ } from './Champ'
import { dansJours } from './dates'
import { STATUTS, type Candidature, type Saisie, type Statut } from './types'

interface Props {
  candidature: Candidature | null // null : nouvelle candidature
  brouillon: Partial<Saisie> | null // valeurs proposées pour une nouvelle candidature
  fermer: () => void
  enregistre: (message: string) => void
  echec: (e: unknown) => boolean // true si la session est terminée
}

export function Formulaire({ candidature, brouillon, fermer, enregistre, echec }: Props) {
  const boite = useRef<HTMLDialogElement>(null)
  const [occupe, setOccupe] = useState(false)
  const [confirmer, setConfirmer] = useState(false)
  const [erreur, setErreur] = useState<ErreurApi | null>(null)

  useEffect(() => {
    if (!boite.current?.open) boite.current?.showModal()
  }, [])

  async function lancer(action: () => Promise<unknown>, message: string) {
    setOccupe(true)
    setErreur(null)
    try {
      await action()
      enregistre(message)
    } catch (e) {
      if (!echec(e)) {
        setErreur(e as ErreurApi)
        setOccupe(false)
      }
    }
  }

  function envoyer(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    const f = new FormData(e.currentTarget)
    const lire = (nom: string) => String(f.get(nom) ?? '')
    const saisie: Saisie = {
      entreprise: lire('entreprise'),
      poste: lire('poste'),
      lieu: lire('lieu') || null,
      lien: lire('lien') || null,
      notes: lire('notes') || null,
      dateEnvoi: lire('dateEnvoi'),
      dateRelance: lire('dateRelance') || null,
      statut: lire('statut') as Statut,
    }
    lancer(
      () => (candidature ? api.modifier(candidature.id, saisie) : api.creer(saisie)),
      candidature ? 'Candidature modifiée' : 'Candidature ajoutée',
    )
  }

  const champs = erreur?.champs ?? {}
  const depart = candidature ?? brouillon

  return (
    <dialog ref={boite} aria-labelledby="titre-formulaire" onClose={fermer}>
      <form onSubmit={envoyer} noValidate>
        <h2 id="titre-formulaire">{candidature ? 'Modifier la candidature' : 'Nouvelle candidature'}</h2>
        {erreur && <p className="alerte" role="alert">{erreur.message}</p>}
        <div className="grille">
          <Champ nom="Entreprise" type="text" name="entreprise" maxLength={120} autoFocus
            defaultValue={depart?.entreprise} erreur={champs.entreprise} />
          <Champ nom="Poste" type="text" name="poste" maxLength={160}
            defaultValue={depart?.poste} erreur={champs.poste} />
          <Champ nom="Lieu" type="text" name="lieu" maxLength={120}
            defaultValue={depart?.lieu ?? ''} erreur={champs.lieu} />
          <Champ nom="Statut" type="liste" name="statut" defaultValue={candidature?.statut ?? 'ENVOYEE'}>
            {Object.entries(STATUTS).map(([cle, nom]) => <option key={cle} value={cle}>{nom}</option>)}
          </Champ>
          <Champ nom="Date d’envoi" type="date" name="dateEnvoi"
            defaultValue={candidature?.dateEnvoi ?? dansJours(0)} erreur={champs.dateEnvoi} />
          <Champ nom="À relancer le" type="date" name="dateRelance"
            defaultValue={candidature ? (candidature.dateRelance ?? '') : dansJours(7)} erreur={champs.dateRelance} />
        </div>
        <Champ nom="Lien de l’annonce" type="url" name="lien" maxLength={500} placeholder="https://"
          defaultValue={depart?.lien ?? ''} erreur={champs.lien} />
        <Champ nom="Notes" name="notes" rows={3} maxLength={2000}
          defaultValue={candidature?.notes ?? ''} erreur={champs.notes} />
        <div className="actions">
          {candidature && (
            <button type="button" className="danger" disabled={occupe}
              onClick={() =>
                confirmer
                  ? lancer(() => api.supprimer(candidature.id), 'Candidature supprimée')
                  : setConfirmer(true)
              }>
              {confirmer ? 'Supprimer définitivement' : 'Supprimer'}
            </button>
          )}
          <button type="button" className="secondaire" onClick={() => boite.current?.close()}>Annuler</button>
          <button className="principal" disabled={occupe}>Enregistrer</button>
        </div>
      </form>
    </dialog>
  )
}
