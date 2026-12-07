import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { errorMessage } from '../../api';
import { ChatService } from '../../services/chat.service';

interface Message {
  author: 'user' | 'assistant';
  text: string;
}

@Component({
  selector: 'app-chat',
  imports: [FormsModule],
  templateUrl: './chat.html',
})
export class Chat {
  private readonly service = inject(ChatService);
  private readonly conversationId = `web-${Date.now()}`;

  readonly messages = signal<Message[]>([]);
  readonly waiting = signal(false);
  readonly error = signal('');
  question = '';

  send(): void {
    const text = this.question.trim();
    if (!text || this.waiting()) {
      return;
    }
    this.question = '';
    this.error.set('');
    this.waiting.set(true);
    this.add({ author: 'user', text });
    this.service.ask(text, this.conversationId).subscribe({
      next: (response) => {
        this.add({ author: 'assistant', text: response.answer });
        this.waiting.set(false);
      },
      error: (e: HttpErrorResponse) => {
        this.error.set(errorMessage(e));
        this.waiting.set(false);
      },
    });
  }

  private add(message: Message): void {
    this.messages.update((list) => [...list, message]);
  }
}
