
import { Pipe, PipeTransform } from '@angular/core';

@Pipe({ name: 'relativeTime', standalone: true, pure: true })
export class RelativeTimePipe implements PipeTransform {
  transform(value?: string | Date): string {
    if (!value) return '';
    const now = new Date().getTime();
    const ts = new Date(value).getTime();
    const d = Math.max(0, now - ts);
    const sec = Math.round(d/1000), min = Math.round(sec/60), h = Math.round(min/60), day = Math.round(h/24);
    if (sec < 60) return 'ora';
    if (min < 60) return `${min} min fa`;
    if (h   < 24) return `${h} h fa`;
    return `${day} g fa`;
  }
}