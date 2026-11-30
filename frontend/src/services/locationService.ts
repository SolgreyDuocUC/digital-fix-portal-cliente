import { api } from "./api";

export interface Region {
  idRegion: number;
  nombre: string;
  numeroRomano?: string;
}

export interface Comuna {
  idComuna: number;
  nombre: string;
}

/** Regiones y comunas del catálogo de ms-workorders (la orden de trabajo exige una comuna válida de ese catálogo). */
export const fetchRegions = (): Promise<Region[]> => api<Region[]>("/ubicaciones/regiones", { auth: false });

export const fetchCommunes = (idRegion: number): Promise<Comuna[]> =>
  api<Comuna[]>(`/ubicaciones/regiones/${idRegion}/comunas`, { auth: false });
