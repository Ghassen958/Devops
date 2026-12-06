import { Component, inject, OnInit, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ProjetService } from '../../services/projet.service';
import { ProjetDetailleService } from '../../services/projet-detaille.service';
import { Projet } from '../../models/projet.model';
import { ProjetDetaille } from '../../models/projet-detaille.model';

@Component({
  selector: 'app-projets',
  imports: [FormsModule, DecimalPipe],
  templateUrl: './projets.html',
  styleUrl: './projets.css'
})
export class ProjetsComponent implements OnInit {
  private service = inject(ProjetService);
  private projetDetailleService = inject(ProjetDetailleService);

  projets = signal<Projet[]>([]);
  showForm = signal(false);
  editMode = signal(false);
  current = signal<Projet>({ sujet: '' });
  detailProjet = signal<Projet | null>(null);
  detailItems = signal<ProjetDetaille[]>([]);

  ngOnInit() { this.load(); }

  load() { this.service.getAll().subscribe(data => this.projets.set(data)); }

  openAdd() {
    this.current.set({ sujet: '' });
    this.editMode.set(false);
    this.detailProjet.set(null);
    this.showForm.set(true);
  }

  edit(p: Projet) {
    this.current.set({ ...p });
    this.editMode.set(true);
    this.detailProjet.set(null);
    this.showForm.set(true);
  }

  save() {
    const obs = this.editMode()
      ? this.service.update(this.current())
      : this.service.add(this.current());
    obs.subscribe(() => { this.load(); this.cancel(); });
  }

  delete(id: number) {
    if (confirm('Supprimer ce projet ?'))
      this.service.delete(id).subscribe(() => this.load());
  }

  cancel() { this.showForm.set(false); }

  update(field: keyof Projet, value: string) {
    this.current.update(c => ({ ...c, [field]: value }));
  }

  viewDetails(p: Projet) {
    if (!p.id) {
      return;
    }
    this.showForm.set(false);
    this.service.getById(p.id).subscribe(data => this.detailProjet.set(data));
    this.projetDetailleService.getByProjet(p.id).subscribe(data => this.detailItems.set(data));
  }

  closeDetails() {
    this.detailProjet.set(null);
    this.detailItems.set([]);
  }
}
