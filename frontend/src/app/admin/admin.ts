import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

interface Pending { id: number; fullName: string; phone: string; dateOfBirth: string; }
interface Verified { userId: number; fullName: string; }
interface Account { userId: number; accountNumber: string; type: string; }

@Component({
  selector: 'app-admin',
  imports: [FormsModule],
  templateUrl: './admin.html',
  styleUrl: './admin.css'
})
export class Admin {
  private http = inject(HttpClient);
  private key: string = crypto.randomUUID();

  pending = signal<Pending[]>([]);
  customers = signal<Verified[]>([]);
  accounts = signal<Account[]>([]);
  message = signal('');
  types = ['SAVINGS', 'CURRENT'];
  to = '';
  amount: number | null = null;

  constructor() {
    this.load();
    this.loadCustomers();
  }

  load() {
    this.http.get<Pending[]>('/api/customers/admin/pending').subscribe({
      next: list => this.pending.set(list),
      error: (e: HttpErrorResponse) =>
        this.message.set(e.status === 403 ? 'Admins only' : 'Could not load')
    });
  }

  loadCustomers() {
    this.http.get<Verified[]>('/api/customers/admin/verified').subscribe(c => this.customers.set(c));
    this.http.get<Account[]>('/api/accounts/admin').subscribe(a => this.accounts.set(a));
  }

  decide(id: number, status: string) {
    this.http.put(`/api/customers/admin/${id}/kyc`, { status }).subscribe({
      next: () => { this.load(); this.loadCustomers(); },
      error: () => this.message.set('Could not update')
    });
  }

  find(userId: number, type: string) {
    return this.accounts().find(a => a.userId === userId && a.type === type);
  }

  open(userId: number, type: string) {
    this.http.post(`/api/accounts/admin?userId=${userId}&type=${type}`, null).subscribe({
      next: () => { this.message.set('Account opened'); this.loadCustomers(); },
      error: e => this.message.set(e.error?.detail ?? 'Could not open account')
    });
  }

  newKey() { this.key = crypto.randomUUID(); }

  deposit() {
    const body = { to: this.to, amount: this.amount };
    this.http.post('/api/accounts/deposit', body, { headers: { 'Idempotency-Key': this.key } })
      .subscribe({
        next: () => {
          this.message.set('Deposit successful');
          this.to = '';
          this.amount = null;
          this.newKey();
        },
        error: e => this.message.set(e.error?.detail ?? 'Deposit failed')
      });
  }
}