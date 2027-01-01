import { DatePipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';

interface AuditRecord { transactionId: number; details: string; recordedAt: string; }

@Component({
  selector: 'app-audit',
  imports: [DatePipe],
  template: `
    <main class="mx-auto max-w-4xl p-6">
      <section class="card">
        <h1 class="font-serif text-2xl">Audit records</h1>
        <p>{{ message() }}</p>
        <table class="mt-3 w-full text-left">
          <tr class="border-b"><th>Recorded</th><th>ID</th><th>Details</th></tr>
          @for (r of records(); track r.transactionId) {
            <tr class="border-b border-[#D5DDDA]">
              <td class="py-2">{{ r.recordedAt | date:'medium' }}</td>
              <td>{{ r.transactionId }}</td>
              <td>{{ r.details }}</td>
            </tr>
          } @empty {
            <tr><td colspan="3">No records yet.</td></tr>
          }
        </table>
      </section>
    </main>
  `
})
export class Audit {
  records = signal<AuditRecord[]>([]);
  message = signal('');

  constructor() {
    inject(HttpClient).get<AuditRecord[]>('/api/audit').subscribe({
      next: r => this.records.set(r),
      error: () => this.message.set('Could not load audit records')
    });
  }
}