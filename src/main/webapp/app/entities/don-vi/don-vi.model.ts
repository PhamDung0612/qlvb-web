export interface IDonVi {
  id: number;
  ma?: string | null;
  ten?: string | null;
  thuTu?: number | null;
  parent?: Pick<IDonVi, 'id' | 'ten'> | null;
}

export type NewDonVi = Omit<IDonVi, 'id'> & { id: null };
