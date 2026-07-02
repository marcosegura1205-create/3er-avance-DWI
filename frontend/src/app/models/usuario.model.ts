export interface Usuario {
  id: number;
  username: string;
  email: string;
  rol: 'ADMIN' | 'RECEPCIONISTA';
  activo: boolean;
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface AuthResponse {
  token: string;
  username: string;
  rol: string;
}