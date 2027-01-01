import { HttpClient } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-password',
  imports: [FormsModule],
  templateUrl: './password.html'
})
export class Password {
  private http = inject(HttpClient);
  message = signal('');
  currentPassword = '';
  newPassword = '';

  save() {
    const body = { currentPassword: this.currentPassword, newPassword: this.newPassword };
    this.http.put('/api/auth/password', body).subscribe({
      next: () => {
        this.currentPassword = this.newPassword = '';
        this.message.set('Password changed');
      },
      error: e => this.message.set(e.error?.detail ?? 'Could not change password')
    });
  }
}