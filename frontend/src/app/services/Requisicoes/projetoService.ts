import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { map, Observable } from 'rxjs';
import { infoProjeto } from '../../model/infoProjeto';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class projetoService {

  constructor(private http: HttpClient) { }

  buscarInfoProjetoPorOrientador(): Observable<infoProjeto[]> {
    return this.http.get<infoProjeto[]>(environment.projectsMeInfoURL);
  }

  buscarInfoProjetoPorOrientando(): Observable<infoProjeto> {
    return this.http.get<infoProjeto[]>(environment.projectsMeInfoURL).pipe(
      map((projetos) => {
        if (projetos.length === 0) {
          throw new Error('Nenhum projeto vinculado à identidade autenticada');
        }
        return projetos[0];
      }),
    );
  }

  setInfoProjeto(infoProjeto: infoProjeto) {
    sessionStorage.setItem('infoProjeto', JSON.stringify(infoProjeto));
  }

  getInfoProjeto(): infoProjeto{
    return JSON.parse(sessionStorage.getItem('infoProjeto') || '{}');
  }
}
