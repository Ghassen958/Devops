export interface Equipe {
  id?: number;
  nom: string;
  specialite: string;
  entrepriseId?: number | null;
  projetIds?: number[];
}
