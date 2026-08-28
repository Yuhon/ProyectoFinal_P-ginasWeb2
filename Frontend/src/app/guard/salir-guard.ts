import { CanDeactivateFn } from '@angular/router';
import { Login } from '../login/login';

export const salirGuard: CanDeactivateFn<Login> = (
  component,
  currentRoute,
  currentState,
  nextState,
) => {
  const valido = component.salirPagina();

  if (valido) {
    return confirm("Estas seguro de querer salir?")
  }
  return true;
};
