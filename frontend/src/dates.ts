/** Les dates de l'API sont au format 2026-12-26, sans heure : on évite tout décalage de fuseau. */
function versDate(iso: string): Date {
  const [annee, mois, jour = 1] = iso.split('-').map(Number)
  return new Date(annee, mois - 1, jour)
}

export function dansJours(jours: number, depuis = new Date()): string {
  const d = new Date(depuis.getFullYear(), depuis.getMonth(), depuis.getDate() + jours)
  const deux = (n: number) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${deux(d.getMonth() + 1)}-${deux(d.getDate())}`
}

export function jour(iso: string): string {
  return versDate(iso).toLocaleDateString('fr-FR', { day: 'numeric', month: 'short', year: 'numeric' })
}

export function moisCourt(iso: string): string {
  return versDate(iso).toLocaleDateString('fr-FR', { month: 'short' })
}

export function moisLong(iso: string): string {
  return versDate(iso).toLocaleDateString('fr-FR', { month: 'long', year: 'numeric' })
}
