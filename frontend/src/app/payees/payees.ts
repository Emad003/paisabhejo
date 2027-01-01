
import { HttpClient } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

interface Payee { id: number; nickname: string; accountNumber: string; }

@Component({
  imports: [FormsModule],
  selector: 'app-payees',
  styleUrl: './payees.css',
  templateUrl: './payees.html',
})
export class Payees {
  private http = inject(HttpClient);
  private url = '/api/accounts/beneficiaries';

  payees = signal<Payee[]>([]);
  message = signal('');
  nickname = '';
  accountNumber = '';

  constructor() { this.load(); }

  load() {
    this.http.get<Payee[]>(this.url).subscribe({
      next: p => this.payees.set(p),
      error: () => this.message.set('Could not load beneficiaries')
    });
  }

  add() {
    const body = { nickname: this.nickname, accountNumber: this.accountNumber };
    this.http.post(this.url, body).subscribe({
      next: () => {
        this.nickname = this.accountNumber = '';
        this.message.set('Beneficiary added');
        this.load();
      },
      error: e => this.message.set(e.error?.detail ?? 'Could not add')
    });
  }

  remove(id: number) {
    this.http.delete(`${this.url}/${id}`).subscribe({
      next: () => this.load(),
      error: () => this.message.set('Could not remove')
    });
  }
}
