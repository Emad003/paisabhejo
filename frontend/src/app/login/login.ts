import { Component, inject, signal, viewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Auth, homeUrl } from '../auth';
import { Captcha } from '../captcha';


@Component({
  selector: 'app-login',
  imports: [FormsModule, RouterLink, Captcha],
  templateUrl: './login.html',
  styleUrl: './login.css'
})
export class Login {
  private auth = inject(Auth);
  private router = inject(Router);
  captcha = viewChild.required(Captcha);

  email = '';
  password = '';
  message = signal('');

  submit() {

    const c = this.captcha();
    this.auth.login(this.email, this.password, c.id, c.answer).subscribe({
      next: () => this.router.navigateByUrl(homeUrl()),
      error: e => {
        this.message.set(e.status === 400 ? 'Wrong or expired CAPTCHA' : 'Invalid email or password');
        c.refresh();
      }
    });
  }
}