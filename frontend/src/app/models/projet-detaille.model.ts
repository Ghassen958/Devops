export interface ProjetDetaille {
  id?: number;
  description: string;
  technologie: string;
  coutProvisoire: number;
  dateDebut: string;
  projetId?: number | null;
}
