import { Component, inject, signal } from '@angular/core';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink],
  templateUrl: './app.html'
})
export class App {
  private router = inject(Router);
  role = signal<string | null>(null);   // null means logged out

  constructor() {
    this.router.events.subscribe(e => {
      if (e instanceof NavigationEnd) this.role.set(this.readRole());
    });
  }

  private readRole(): string | null {
    const token = sessionStorage.getItem('token');
    if (!token) return null;
    const payload = JSON.parse(atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')));
    if (payload.exp * 1000 < Date.now()) {
      sessionStorage.removeItem('token');
      return null;
    }
    return payload.role;
  }

  logout() {
    sessionStorage.removeItem('token');
    this.router.navigateByUrl('/');
  }
}