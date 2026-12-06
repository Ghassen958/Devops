import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { EntrepriseService } from '../../services/entreprise.service';
import { EquipeService } from '../../services/equipe.service';
import { Entreprise } from '../../models/entreprise.model';
import { Equipe } from '../../models/equipe.model';

@Component({
  selector: 'app-entreprises',
  imports: [FormsModule],
  templateUrl: './entreprises.html',
  styleUrl: './entreprises.css'
})
export class EntreprisesComponent implements OnInit {
  private service = inject(EntrepriseService);
  private equipeService = inject(EquipeService);

  entreprises = signal<Entreprise[]>([]);
  showForm = signal(false);
  editMode = signal(false);
  current = signal<Entreprise>({ nom: '', adresse: '' });
  detailEntreprise = signal<Entreprise | null>(null);
  detailEquipes = signal<Equipe[]>([]);

  ngOnInit() { this.load(); }

  load() {
    this.service.getAll().subscribe(data => this.entreprises.set(data));
  }

  openAdd() {
    this.current.set({ nom: '', adresse: '' });
    this.editMode.set(false);
    this.detailEntreprise.set(null);
    this.showForm.set(true);
  }

  edit(e: Entreprise) {
    this.current.set({ ...e });
    this.editMode.set(true);
    this.detailEntreprise.set(null);
    this.showForm.set(true);
  }

  save() {
    const obs = this.editMode()
      ? this.service.update(this.current())
      : this.service.add(this.current());
    obs.subscribe(() => { this.load(); this.cancel(); });
  }

  delete(id: number) {
    if (confirm('Supprimer cette entreprise ?'))
      this.service.delete(id).subscribe(() => this.load());
  }

  cancel() { this.showForm.set(false); }

  update(field: keyof Entreprise, value: string) {
    this.current.update(c => ({ ...c, [field]: value }));
  }

  viewDetails(e: Entreprise) {
    if (!e.id) {
      return;
    }
    this.showForm.set(false);
    this.service.getById(e.id).subscribe(data => this.detailEntreprise.set(data));
    this.equipeService.getByEntreprise(e.id).subscribe(data => this.detailEquipes.set(data));
  }

  closeDetails() {
    this.detailEntreprise.set(null);
    this.detailEquipes.set([]);
  }
}
