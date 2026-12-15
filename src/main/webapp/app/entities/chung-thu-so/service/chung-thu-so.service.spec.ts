import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { IChungThuSo } from '../chung-thu-so.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../chung-thu-so.test-samples';

import { ChungThuSoService, RestChungThuSo } from './chung-thu-so.service';

const requireRestSample: RestChungThuSo = {
  ...sampleWithRequiredData,
  hieuLucTu: sampleWithRequiredData.hieuLucTu?.toJSON(),
  hieuLucDen: sampleWithRequiredData.hieuLucDen?.toJSON(),
};

describe('ChungThuSo Service', () => {
  let service: ChungThuSoService;
  let httpMock: HttpTestingController;
  let expectedResult: IChungThuSo | IChungThuSo[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(ChungThuSoService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  describe('Service methods', () => {
    it('should find an element', () => {
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.find(123).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should create a ChungThuSo', () => {
      const chungThuSo = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(chungThuSo).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a ChungThuSo', () => {
      const chungThuSo = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(chungThuSo).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a ChungThuSo', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of ChungThuSo', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a ChungThuSo', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests).toHaveLength(1);
    });

    describe('addChungThuSoToCollectionIfMissing', () => {
      it('should add a ChungThuSo to an empty array', () => {
        const chungThuSo: IChungThuSo = sampleWithRequiredData;
        expectedResult = service.addChungThuSoToCollectionIfMissing([], chungThuSo);
        expect(expectedResult).toEqual([chungThuSo]);
      });

      it('should not add a ChungThuSo to an array that contains it', () => {
        const chungThuSo: IChungThuSo = sampleWithRequiredData;
        const chungThuSoCollection: IChungThuSo[] = [
          {
            ...chungThuSo,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addChungThuSoToCollectionIfMissing(chungThuSoCollection, chungThuSo);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a ChungThuSo to an array that doesn't contain it", () => {
        const chungThuSo: IChungThuSo = sampleWithRequiredData;
        const chungThuSoCollection: IChungThuSo[] = [sampleWithPartialData];
        expectedResult = service.addChungThuSoToCollectionIfMissing(chungThuSoCollection, chungThuSo);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(chungThuSo);
      });

      it('should add only unique ChungThuSo to an array', () => {
        const chungThuSoArray: IChungThuSo[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const chungThuSoCollection: IChungThuSo[] = [sampleWithRequiredData];
        expectedResult = service.addChungThuSoToCollectionIfMissing(chungThuSoCollection, ...chungThuSoArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const chungThuSo: IChungThuSo = sampleWithRequiredData;
        const chungThuSo2: IChungThuSo = sampleWithPartialData;
        expectedResult = service.addChungThuSoToCollectionIfMissing([], chungThuSo, chungThuSo2);
        expect(expectedResult).toEqual([chungThuSo, chungThuSo2]);
      });

      it('should accept null and undefined values', () => {
        const chungThuSo: IChungThuSo = sampleWithRequiredData;
        expectedResult = service.addChungThuSoToCollectionIfMissing([], null, chungThuSo, undefined);
        expect(expectedResult).toEqual([chungThuSo]);
      });

      it('should return initial array if no ChungThuSo is added', () => {
        const chungThuSoCollection: IChungThuSo[] = [sampleWithRequiredData];
        expectedResult = service.addChungThuSoToCollectionIfMissing(chungThuSoCollection, undefined, null);
        expect(expectedResult).toEqual(chungThuSoCollection);
      });
    });

    describe('compareChungThuSo', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareChungThuSo(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 4600 };
        const entity2 = null;

        const compareResult1 = service.compareChungThuSo(entity1, entity2);
        const compareResult2 = service.compareChungThuSo(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 4600 };
        const entity2 = { id: 16328 };

        const compareResult1 = service.compareChungThuSo(entity1, entity2);
        const compareResult2 = service.compareChungThuSo(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 4600 };
        const entity2 = { id: 4600 };

        const compareResult1 = service.compareChungThuSo(entity1, entity2);
        const compareResult2 = service.compareChungThuSo(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
