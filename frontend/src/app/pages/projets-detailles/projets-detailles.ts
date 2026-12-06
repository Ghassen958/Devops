import { Component, inject, OnInit, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ProjetDetailleService } from '../../services/projet-detaille.service';
import { ProjetService } from '../../services/projet.service';
import { ProjetDetaille } from '../../models/projet-detaille.model';
import { Projet } from '../../models/projet.model';

@Component({
  selector: 'app-projets-detailles',
  imports: [FormsModule, DecimalPipe],
  templateUrl: './projets-detailles.html',
  styleUrl: './projets-detailles.css'
})
export class ProjetsDetaillesComponent implements OnInit {
  private service = inject(ProjetDetailleService);
  private projetService = inject(ProjetService);

  projetsDetailles = signal<ProjetDetaille[]>([]);
  projets = signal<Projet[]>([]);
  showForm = signal(false);
  editMode = signal(false);
  selectedProjetId = signal<number | null>(null);
  current = signal<ProjetDetaille>({
    description: '', technologie: '', coutProvisoire: 0, dateDebut: ''
  });

  assignTarget = signal<ProjetDetaille | null>(null);
  assignProjetId = signal<number | null>(null);
  detailItem = signal<ProjetDetaille | null>(null);

  ngOnInit() { this.load(); this.loadProjets(); }

  load() { this.service.getAll().subscribe(data => this.projetsDetailles.set(data)); }
  loadProjets() { this.projetService.getAll().subscribe(data => this.projets.set(data)); }

  openAdd() {
    this.current.set({ description: '', technologie: '', coutProvisoire: 0, dateDebut: '' });
    this.selectedProjetId.set(null);
    this.editMode.set(false);
    this.assignTarget.set(null);
    this.detailItem.set(null);
    this.showForm.set(true);
  }

  edit(pd: ProjetDetaille) {
    this.current.set({ ...pd });
    this.selectedProjetId.set(pd.projetId ?? null);
    this.editMode.set(true);
    this.assignTarget.set(null);
    this.detailItem.set(null);
    this.showForm.set(true);
  }

  save() {
    const payload: ProjetDetaille = {
      ...this.current(),
      projetId: this.selectedProjetId()
    };
    const obs = this.editMode()
      ? this.service.update(payload)
      : this.service.add(payload);
    obs.subscribe(() => { this.load(); this.cancel(); });
  }

  delete(id: number) {
    if (confirm('Supprimer ce projet détaillé ?'))
      this.service.delete(id).subscribe(() => this.load());
  }

  cancel() { this.showForm.set(false); }

  update(field: keyof ProjetDetaille, value: string | number) {
    this.current.update(c => ({ ...c, [field]: value }));
  }

  openAssign(pd: ProjetDetaille) {
    this.showForm.set(false);
    this.detailItem.set(null);
    this.assignTarget.set(pd);
    this.assignProjetId.set(pd.projetId ?? null);
  }

  closeAssign() {
    this.assignTarget.set(null);
  }

  assignProjet() {
    const target = this.assignTarget();
    const projId = this.assignProjetId();
    if (!target?.id || !projId) {
      return;
    }
    this.service.assignToProjet(target.id, projId).subscribe(() => {
      this.assignTarget.set(null);
      this.load();
    });
  }

  viewDetails(pd: ProjetDetaille) {
    if (!pd.id) {
      return;
    }
    this.showForm.set(false);
    this.assignTarget.set(null);
    this.service.getById(pd.id).subscribe(data => this.detailItem.set(data));
  }

  closeDetails() {
    this.detailItem.set(null);
  }

  getProjetSujet(projetId?: number | null): string {
    if (projetId == null) {
      return '—';
    }
    return this.projets().find(p => p.id === projetId)?.sujet ?? `#${projetId}`;
  }
}
