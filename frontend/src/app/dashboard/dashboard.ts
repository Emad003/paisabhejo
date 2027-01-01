import { CurrencyPipe, DatePipe } from '@angular/common';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

interface Account { accountNumber: string; type: string; balance: number; }
interface Line { transactionId: number; amount: number; createdAt: string; }
interface Customer { fullName: string; kycStatus: string; }
interface Notice { id: number; message: string; }
interface Payee { id: number; nickname: string; accountNumber: string; }

@Component({
  selector: 'app-dashboard',
  imports: [FormsModule, RouterLink, CurrencyPipe, DatePipe],
  templateUrl: './dashboard.html'
})
export class Dashboard {
  private http = inject(HttpClient);
  private router = inject(Router);
  private key: string = crypto.randomUUID();

  customer = signal<Customer | null>(null);
  accounts = signal<Account[]>([]);
  lines = signal<Line[]>([]);
  notifications = signal<Notice[]>([]);
  payees = signal<Payee[]>([]);
  selected = signal('');
  message = signal('');
  confirming = signal(false);
  total = computed(() => this.accounts().reduce((sum, a) => sum + a.balance, 0));

  from = '';
  to = '';
  amount: number | null = null;

  constructor() {
    this.http.get<Customer>('/api/customers/me').subscribe({
      next: c => this.customer.set(c),
      error: () => this.customer.set(null)
    });
    this.http.get<Payee[]>('/api/accounts/beneficiaries').subscribe({
      next: p => this.payees.set(p),
      error: () => this.payees.set([])
    });
    this.load();
  }

  load() {
    this.http.get<Account[]>('/api/accounts').subscribe({
      next: a => this.accounts.set(a),
      error: (e: HttpErrorResponse) => {
        if (e.status === 401) {
          sessionStorage.removeItem('token');
          this.router.navigateByUrl('/login');
        }
      }
    });
    this.http.get<Notice[]>('/api/notifications').subscribe({
      next: n => this.notifications.set(n),
      error: () => this.notifications.set([])
    });
  }

 

  history(number: string) {
    this.selected.set(number);
    this.http.get<Line[]>(`/api/accounts/${number}/transactions`)
      .subscribe(l => this.lines.set(l));
  }

  changed() {
    this.key = crypto.randomUUID();
    this.confirming.set(false);
  }

  review() {
    if (!this.from || !this.to || !this.amount || this.amount <= 0) {
      this.message.set('Fill in all fields with a valid amount');
      return;
    }
    this.message.set('');
    this.confirming.set(true);
  }

  transfer() {
    this.confirming.set(false);
    const body = { from: this.from, to: this.to, amount: this.amount };
    this.http.post('/api/accounts/transfer', body, { headers: { 'Idempotency-Key': this.key } })
      .subscribe({
        next: () => {
          this.to = '';
          this.amount = null;
          this.changed();
          this.message.set('Transfer successful');
          this.load();
          if (this.selected()) this.history(this.selected());
        },
        error: e => this.message.set(e.error?.detail ?? 'Transfer failed')
      });
  }
}