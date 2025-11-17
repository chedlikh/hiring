import { Injectable } from '@angular/core';
import { HttpInterceptor, HttpRequest, HttpHandler, HttpEvent, HttpErrorResponse } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { AuthService } from '../services/auth-service';
import { Router } from '@angular/router';

@Injectable()
export class AuthInterceptor implements HttpInterceptor {
  constructor(private authService: AuthService, private router: Router) {}

  intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    if (req.url.includes('/authenticate') || req.url.includes('/refresh-token')) {
      console.log('Skipping interceptor for:', req.url);
      return next.handle(req);
    }

    const token = this.authService.getToken();
    let authReq = req;

    if (token) {
      console.log('Interceptor adding token:', token);
      authReq = req.clone({
        setHeaders: {
          Authorization: `Bearer ${token.trim()}`
        },
        withCredentials: true
      });
      console.log('Request headers:', authReq.headers);
    } else {
      console.warn('No token found for request:', req.url);
    }

    return next.handle(authReq).pipe(
      catchError((error: HttpErrorResponse) => {
        console.error('HTTP error for URL:', req.url, error);
        if (error.status === 401) {
          console.warn('Unauthorized - Logging out');
          this.authService.logout();
          this.router.navigate(['/login'], { queryParams: { error: 'Session expired' } });
        } else if (error.status === 403) {
          console.warn('Access denied for:', req.url);
          // Avoid logging out for /api/quizzes to debug the issue
          // Optionally show a user-friendly message
        }
        return throwError(() => error);
      })
    );
  }
}