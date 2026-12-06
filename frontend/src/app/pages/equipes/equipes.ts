import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { EquipeService } from '../../services/equipe.service';
import { EntrepriseService } from '../../services/entreprise.service';
import { ProjetService } from '../../services/projet.service';
import { Equipe } from '../../models/equipe.model';
import { Entreprise } from '../../models/entreprise.model';
import { Projet } from '../../models/projet.model';

@Component({
  selector: 'app-equipes',
  imports: [FormsModule],
  templateUrl: './equipes.html',
  styleUrl: './equipes.css'
})
export class EquipesComponent implements OnInit {
  private service = inject(EquipeService);
  private entrepriseService = inject(EntrepriseService);
  private projetService = inject(ProjetService);

  equipes = signal<Equipe[]>([]);
  entreprises = signal<Entreprise[]>([]);
  projets = signal<Projet[]>([]);
  showForm = signal(false);
  editMode = signal(false);
  current = signal<Equipe>({ nom: '', specialite: '' });
  selectedEntrepriseId = signal<number | null>(null);
  selectedProjetIds = signal<number[]>([]);

  assignTarget = signal<Equipe | null>(null);
  assignEntrepriseId = signal<number | null>(null);
  assignProjetId = signal<number | null>(null);

  ngOnInit() {
    this.load();
    this.loadEntreprises();
    this.loadProjets();
  }

  load() { this.service.getAll().subscribe(data => this.equipes.set(data)); }
  loadEntreprises() { this.entrepriseService.getAll().subscribe(data => this.entreprises.set(data)); }
  loadProjets() { this.projetService.getAll().subscribe(data => this.projets.set(data)); }

  openAdd() {
    this.current.set({ nom: '', specialite: '' });
    this.selectedEntrepriseId.set(null);
    this.selectedProjetIds.set([]);
    this.editMode.set(false);
    this.assignTarget.set(null);
    this.showForm.set(true);
  }

  edit(e: Equipe) {
    this.current.set({ ...e });
    this.selectedEntrepriseId.set(e.entrepriseId ?? null);
    this.selectedProjetIds.set([...(e.projetIds ?? [])]);
    this.editMode.set(true);
    this.assignTarget.set(null);
    this.showForm.set(true);
  }

  save() {
    const payload: Equipe = {
      ...this.current(),
      entrepriseId: this.selectedEntrepriseId(),
      projetIds: this.selectedProjetIds()
    };
    const obs = this.editMode()
      ? this.service.update(payload)
      : this.service.add(payload);
    obs.subscribe(() => { this.load(); this.cancel(); });
  }

  delete(id: number) {
    if (confirm('Supprimer cette équipe ?'))
      this.service.delete(id).subscribe(() => this.load());
  }

  cancel() { this.showForm.set(false); }

  update(field: keyof Equipe, value: string) {
    this.current.update(c => ({ ...c, [field]: value }));
  }

  toggleProjet(projetId: number) {
    this.selectedProjetIds.update(ids =>
      ids.includes(projetId) ? ids.filter(id => id !== projetId) : [...ids, projetId]
    );
  }

  openAssign(e: Equipe) {
    this.showForm.set(false);
    this.assignTarget.set(e);
    this.assignEntrepriseId.set(e.entrepriseId ?? null);
    this.assignProjetId.set(null);
  }

  closeAssign() {
    this.assignTarget.set(null);
  }

  assignEntreprise() {
    const target = this.assignTarget();
    const entId = this.assignEntrepriseId();
    if (!target?.id || !entId) {
      return;
    }
    this.service.assignToEntreprise(target.id, entId).subscribe(updated => {
      this.assignTarget.set(updated);
      this.load();
    });
  }

  assignProjet() {
    const target = this.assignTarget();
    const projId = this.assignProjetId();
    if (!target?.id || !projId) {
      return;
    }
    this.service.assignToProjet(target.id, projId).subscribe(updated => {
      this.assignTarget.set(updated);
      this.assignProjetId.set(null);
      this.load();
    });
  }

  getEntrepriseNom(entrepriseId?: number | null): string {
    if (entrepriseId == null) {
      return '—';
    }
    return this.entreprises().find(ent => ent.id === entrepriseId)?.nom ?? `#${entrepriseId}`;
  }

  getProjetSujet(projetId: number): string {
    return this.projets().find(p => p.id === projetId)?.sujet ?? `#${projetId}`;
  }
}
