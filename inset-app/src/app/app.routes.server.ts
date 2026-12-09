import { RenderMode, ServerRoute } from '@angular/ssr';

// Le catalogue sera chargé à la requête, sans exiger le backend lors du build.
export const serverRoutes: ServerRoute[] = [
  { path: '**', renderMode: RenderMode.Server },
];
