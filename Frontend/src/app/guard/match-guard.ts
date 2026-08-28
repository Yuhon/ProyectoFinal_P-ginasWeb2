import { CanMatchFn } from '@angular/router';

export const matchGuard: CanMatchFn = (route, segments) => {
  const valido = localStorage.getItem("token") !== null;
  return valido;
};
