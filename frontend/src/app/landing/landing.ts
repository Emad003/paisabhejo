import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-landing',
  imports: [RouterLink],
  templateUrl: './landing.html',
  styleUrl: './landing.css'
})
export class Landing {
  edge = [-4, -3, -2, -1, 0, 1, 2, 3, 4];   // coin thickness
  services = [
    { name: 'Savings and current accounts', text: 'The bank opens your account once your KYC is approved.' },
    { name: 'Money transfers', text: 'Send money to another StreamLedger account.' },
    { name: 'Transaction history', text: 'See every entry on your account.' },
    { name: 'Alerts', text: 'Get a notification when money is sent or received.' }
  ];
  steps = ['Create your login', 'Submit your KYC details', 'Wait for approval', 'Get your account from the bank'];
  safeguards = [
    'Your login locks for 15 minutes after five wrong passwords.',
    'Retrying the same transfer does not charge you twice.',
    'Each transfer is recorded as a matching debit and credit.'
  ];

  tilt(e: PointerEvent) {
    const box = e.currentTarget as HTMLElement;
    const r = box.getBoundingClientRect();
    box.style.setProperty('--ry', `${((e.clientX - r.left) / r.width - 0.5) * 30}deg`);
    box.style.setProperty('--rx', `${((e.clientY - r.top) / r.height - 0.5) * -20}deg`);
  }

  level(e: PointerEvent) {
    const box = e.currentTarget as HTMLElement;
    box.style.removeProperty('--ry');
    box.style.removeProperty('--rx');
  }
}