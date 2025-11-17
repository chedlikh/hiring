import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { environment } from 'src/environments/environment';
import { jwtDecode } from 'jwt-decode';
import { tap } from 'rxjs/operators';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiUrl = environment.apiUrl;
  private readonly tokenKey = 'auth_token';
  private readonly refreshTokenKey = 'refresh_token';

  constructor(private http: HttpClient) {}

  Auth(data: any): Observable<any> {
    return this.http.post(`${this.apiUrl}/authenticate`, data).pipe(
      tap((response: any) => {
        if (response.token && response.refreshToken) {
          this.saveTokens(response.token, response.refreshToken);
        } else {
          console.error('Invalid authentication response:', response);
          throw new Error('Authentication response missing tokens');
        }
      })
    );
  }

  saveTokens(accessToken: string, refreshToken: string): void {
    if (accessToken && accessToken.split('.').length === 3) {
      localStorage.setItem(this.tokenKey, accessToken);
      console.log('Saved accessToken:', accessToken);
    } else {
      console.error('Invalid accessToken format:', accessToken);
      throw new Error('Invalid access token format');
    }
    if (refreshToken && refreshToken.split('.').length === 3) {
      localStorage.setItem(this.refreshTokenKey, refreshToken);
      console.log('Saved refreshToken:', refreshToken);
    } else {
      console.error('Invalid refreshToken format:', refreshToken);
      throw new Error('Invalid refresh token format');
    }
  }

  getToken(): string | null {
    const token = localStorage.getItem(this.tokenKey);
    console.log('Retrieved auth_token:', token);
    return token;
  }

  getRefreshToken(): string | null {
    const refreshToken = localStorage.getItem(this.refreshTokenKey);
    console.log('Retrieved refresh_token:', refreshToken);
    return refreshToken;
  }

  getUserDetails(): any {
    const token = this.getToken();
    if (token) {
      try {
        const decoded: any = jwtDecode(token);
        console.log('Decoded JWT:', decoded);
        return decoded.user || {};
      } catch (error) {
        console.error('Error decoding token:', error);
        return {};
      }
    }
    return {};
  }

  logout(): void {
    localStorage.removeItem(this.tokenKey);
    localStorage.removeItem(this.refreshTokenKey);
    console.log('User logged out');
  }

  isLoggedIn(): boolean {
    return !!this.getToken();
  }

  forgotPassword(email: string): Observable<any> {
    return this.http.post(`${this.apiUrl}/forgot-password`, { email });
  }

  resetPassword(token: string, newPassword: string): Observable<any> {
    return this.http.post(`${this.apiUrl}/reset-password`, { token, newPassword });
  }
}