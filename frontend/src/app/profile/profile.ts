import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
interface Customer { fullName: string; phone: string; dateOfBirth: string; kycStatus: string; }


@Component({
  imports: [FormsModule, RouterLink],
  selector: 'app-profile',
  styleUrl: './profile.css',
  templateUrl: './profile.html',
})
export class Profile {
  private http = inject(HttpClient);
  customer = signal<Customer | null>(null);
  message = signal('');
  form = { fullName: '', phone: '', dateOfBirth: '' };
  newPhone = '';

  constructor() {
    this.http.get<Customer>('/api/customers/me').subscribe({
      next: c => this.customer.set(c),
      error: (e: HttpErrorResponse) => {
        if (e.status !== 404) this.message.set('Could not load profile');
      }
    });
  }

  save() {
    this.http.post<Customer>('/api/customers/me', this.form).subscribe({
      next: c => this.customer.set(c),
      error: e => this.message.set(e.error?.detail ?? 'Could not save')
    });
  }

  updatePhone() {
    this.http.put<Customer>('/api/customers/me/phone', { phone: this.newPhone }).subscribe({
      next: c => { this.customer.set(c); this.newPhone = ''; this.message.set('Phone updated'); },
      error: e => this.message.set(e.error?.detail ?? 'Could not update phone')
    });
  }
}
