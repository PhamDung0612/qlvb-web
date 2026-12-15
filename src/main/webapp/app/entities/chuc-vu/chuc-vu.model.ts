export interface IChucVu {
  id: number;
  ma?: string | null;
  ten?: string | null;
  capBac?: number | null;
}

export type NewChucVu = Omit<IChucVu, 'id'> & { id: null };
