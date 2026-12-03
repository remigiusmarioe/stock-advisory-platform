import { HttpInterceptorFn } from '@angular/common/http';
import { environment } from '../../environments/environment';
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const token = localStorage.getItem('stock_advisory_token');
  const isAuth = req.url.includes('/advisors/login') || req.url.includes('/advisors/register');
  const outgoing = token && !isAuth && req.url.startsWith(environment.apiUrl)
    ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req;
  return next(outgoing);
};
