import { Component } from '@angular/core';
import { ThemeOptions } from '../../../../../theme-options';
import { AuthService } from 'src/app/core/services/auth-service';
import { Router } from '@angular/router';
import { ToastrService } from 'ngx-toastr';

@Component({
  selector: 'app-user-box',
  templateUrl: './user-box.component.html',
  styleUrls: ['./user-box.component.scss']
})
export class UserBoxComponent {
  // Propriétés manquantes → AJOUTÉES
  userAvatar = './assets/images/avatars/1.jpg'; // Change selon ton besoin
  userName = 'John Doe'; // Remplace par this.authService.getUserName() si disponible

  constructor(
    public globals: ThemeOptions,
    private authService: AuthService,
    private router: Router,
    private toastr: ToastrService
  ) {}

  isLoggedIn(): boolean {
    return this.authService.isLoggedIn();
  }

  logout(): void {
    this.authService.logout();
    this.toastr.success('Déconnexion réussie');
    this.router.navigate(['/login']);
  }
}