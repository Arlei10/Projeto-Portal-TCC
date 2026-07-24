import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Usuario } from '../../model/Usuario';

@Injectable({
  providedIn: 'root'
})
export class PerfilService {
  constructor(private http: HttpClient) {}

  getDadosUsuario(): Observable<Usuario> {
    return this.http.get<Usuario>(environment.perfilURL);
  }
}
