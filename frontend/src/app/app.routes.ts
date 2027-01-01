import { inject } from '@angular/core';
import { Router, Routes } from '@angular/router';
import { Admin } from './admin/admin';
import { Audit } from './audit';
import { Dashboard } from './dashboard/dashboard';
import { Landing } from './landing/landing';
import { Login } from './login/login';
import { Password } from './password/password';
import { Payees } from './payees/payees';
import { Profile } from './profile/profile';
import { Register } from './register/register';
import { Auth, homeUrl } from './auth';

const loggedIn = () =>
  sessionStorage.getItem('token') ? true : inject(Router).parseUrl('/login');
const guest = () =>
  sessionStorage.getItem('token') ? inject(Router).parseUrl(homeUrl()) : true;

export const routes: Routes = [
  { path: '', component: Landing, canActivate: [guest] },
  { path: 'login', component: Login, canActivate: [guest] },
  { path: 'register', component: Register, canActivate: [guest] },
  { path: 'dashboard', component: Dashboard, canActivate: [loggedIn] },
  { path: 'profile', component: Profile, canActivate: [loggedIn] },
  { path: 'payees', component: Payees, canActivate: [loggedIn] },
  { path: 'password', component: Password, canActivate: [loggedIn] },
  { path: 'admin', component: Admin, canActivate: [loggedIn] },
  { path: 'audit', component: Audit, canActivate: [loggedIn] }
];