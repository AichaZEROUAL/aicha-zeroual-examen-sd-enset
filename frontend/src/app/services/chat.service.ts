import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { API_URL } from '../api';
import { ChatResponse } from '../models';

@Injectable({ providedIn: 'root' })
export class ChatService {
  private readonly http = inject(HttpClient);

  ask(question: string, conversationId: string): Observable<ChatResponse> {
    return this.http.get<ChatResponse>(`${API_URL}/chat`, { params: { question, conversationId } });
  }
}
