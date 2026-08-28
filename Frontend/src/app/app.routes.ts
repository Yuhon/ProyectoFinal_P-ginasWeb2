import { Routes } from '@angular/router';
import { Home } from './home/home';
import { Perfil } from './perfil/perfil';
import { Login } from './login/login';
import { Depositos } from './depositos/depositos';
import { Administracion } from './administracion/administracion';
import { authGuard } from './guard/auth-guard';
import { childGuard } from './guard/child-guard';
import { salirGuard } from './guard/salir-guard';
import { Home2 } from './home2/home2';
import { matchGuard } from './guard/match-guard';

export const routes: Routes = [

    { path: "", component: Home },

    { path: "home", component: Home2, canMatch:[matchGuard]},
    { path: "home", component: Home },
    
    {
        path: "loged",
        canActivateChild: [childGuard],
        children: [
            { path: "perfil", component: Perfil },
            { path: "depositos", component: Depositos },
        ]
    },

    { path: "administracion", component: Administracion, canActivate: [authGuard] },

    { path: "login", component: Login, canDeactivate:[salirGuard]},
    { path: "**", component: Home },
];
