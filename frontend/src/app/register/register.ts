import { Component, inject, signal, viewChild } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { Auth } from '../auth';
import { FormsModule } from '@angular/forms';
import { Captcha } from '../captcha';

@Component({
  imports: [FormsModule, RouterLink,Captcha],
  selector: 'app-register',
  styleUrl: './register.css',
  templateUrl: './register.html',
})
export class Register {
  private auth = inject(Auth);
  private router = inject(Router);
  captcha = viewChild.required(Captcha);

  email = '';
  password = '';
  confirm = '';
  message = signal('');

  register() {
    if (this.password.length < 8) {
      this.message.set('Password needs at least 8 characters');
      return;
    }
    if (this.password !== this.confirm) {
      this.message.set('Passwords do not match');
      return;
    }
    const c = this.captcha();
    this.auth.register(this.email, this.password, c.id, c.answer).subscribe({
      next: () => this.router.navigateByUrl('/login'),
      error: e => {
        this.message.set(e.status === 409 ? 'Email already registered' : 'Check the CAPTCHA and your details');
        c.refresh();
      }
    });
  }
}