import { HttpClient } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-captcha',
  imports: [FormsModule],
  template: `
    <div class="flex items-center gap-3">
      @if (image()) { <img [src]="image()" alt="CAPTCHA characters" class="rounded border"> }
      <button type="button" (click)="refresh()" class="link">New code</button>
    </div>
    <input [(ngModel)]="answer" [ngModelOptions]="{standalone: true}"
           placeholder="Type the characters" autocomplete="off" class="field mt-2">
  `
})
export class Captcha {
  private http = inject(HttpClient);
  image = signal('');
  id = '';
  answer = '';

  constructor() { this.refresh(); }

  refresh() {
    this.http.get<{ id: string; image: string }>('/api/auth/captcha').subscribe(c => {
      this.id = c.id;
      this.answer = '';
      this.image.set(c.image);
    });
  }
}