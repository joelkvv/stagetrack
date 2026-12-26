/** L'adresse après « # » dit quelle page afficher : #offres?quoi=java&ou=rennes ou #suivi */
export interface Criteres {
  quoi: string
  ou: string
  stage: boolean
  page: number
}

export function lireCriteres(hash: string): Criteres | null {
  if (!/^#offres(\?|$)/.test(hash)) return null
  const p = new URLSearchParams(hash.split('?')[1] ?? '')
  const page = Number(p.get('page') ?? 1)
  return {
    quoi: p.get('quoi') ?? '',
    ou: p.get('ou') ?? '',
    stage: p.get('stage') !== 'non',
    page: Number.isInteger(page) && page >= 1 ? page : 1,
  }
}

export function ecrireCriteres({ quoi, ou, stage, page }: Criteres): string {
  const p = new URLSearchParams({ quoi })
  if (ou) p.set('ou', ou)
  if (!stage) p.set('stage', 'non')
  if (page > 1) p.set('page', String(page))
  return `#offres?${p}`
}
