// src/app/status/status.component.ts
import { Component, OnInit } from '@angular/core';
import { AuthService } from 'src/app/core/services/auth-service';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { catchError } from 'rxjs/operators';
import { throwError } from 'rxjs';

@Component({
  selector: 'app-status',
  templateUrl: './status.component.html',
  styleUrls: ['./status.component.scss']
})
export class StatusComponent implements OnInit {
  progress: any = { percentage: 0, stage: 'REGISTERED' };
  loading = true;
  error: string | null = null;
  isSidebarCollapsed = false;

  private progressMap: { [key: string]: number } = {
    'REGISTERED': 20,
    'CV_UPLOADED': 40,
    'CV_VERIFIED': 60,
    'QUIZ_ACCEPTED': 70,
    'QUIZ_PASSED': 85,
    'ENTRETIEN': 100
  };

  constructor(private authService: AuthService, private http: HttpClient) {}

  ngOnInit(): void {
    if (!this.authService.isLoggedIn()) {
      this.error = 'Please log in to view your progress';
      this.loading = false;
      return;
    }
    this.fetchProgress();
  }

  fetchProgress(): void {
    const token = this.authService.getToken();
    if (!token) {
      this.error = 'No authentication token found';
      this.loading = false;
      return;
    }

    this.http.get<any>('http://localhost:8989/api/progress/user', {
      headers: new HttpHeaders({ 'Authorization': `Bearer ${token.trim()}` })
    }).pipe(
      catchError(error => {
        this.error = error.error?.error || 'Failed to fetch progress';
        this.loading = false;
        return throwError(() => error);
      })
    ).subscribe(
      (data) => {
        const stage = data.stage || 'REGISTERED';
        this.progress = {
          percentage: this.progressMap[stage] || 0,
          stage: stage
        };
        this.loading = false;
      }
    );
  }

  toggleSidebar(): void {
    this.isSidebarCollapsed = !this.isSidebarCollapsed;
  }
}