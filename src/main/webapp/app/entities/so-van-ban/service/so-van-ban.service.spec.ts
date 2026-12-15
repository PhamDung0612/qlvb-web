import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { ISoVanBan } from '../so-van-ban.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../so-van-ban.test-samples';

import { SoVanBanService } from './so-van-ban.service';

const requireRestSample: ISoVanBan = {
  ...sampleWithRequiredData,
};

describe('SoVanBan Service', () => {
  let service: SoVanBanService;
  let httpMock: HttpTestingController;
  let expectedResult: ISoVanBan | ISoVanBan[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(SoVanBanService);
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

    it('should create a SoVanBan', () => {
      const soVanBan = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(soVanBan).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a SoVanBan', () => {
      const soVanBan = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(soVanBan).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a SoVanBan', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of SoVanBan', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a SoVanBan', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests).toHaveLength(1);
    });

    describe('addSoVanBanToCollectionIfMissing', () => {
      it('should add a SoVanBan to an empty array', () => {
        const soVanBan: ISoVanBan = sampleWithRequiredData;
        expectedResult = service.addSoVanBanToCollectionIfMissing([], soVanBan);
        expect(expectedResult).toEqual([soVanBan]);
      });

      it('should not add a SoVanBan to an array that contains it', () => {
        const soVanBan: ISoVanBan = sampleWithRequiredData;
        const soVanBanCollection: ISoVanBan[] = [
          {
            ...soVanBan,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addSoVanBanToCollectionIfMissing(soVanBanCollection, soVanBan);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a SoVanBan to an array that doesn't contain it", () => {
        const soVanBan: ISoVanBan = sampleWithRequiredData;
        const soVanBanCollection: ISoVanBan[] = [sampleWithPartialData];
        expectedResult = service.addSoVanBanToCollectionIfMissing(soVanBanCollection, soVanBan);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(soVanBan);
      });

      it('should add only unique SoVanBan to an array', () => {
        const soVanBanArray: ISoVanBan[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const soVanBanCollection: ISoVanBan[] = [sampleWithRequiredData];
        expectedResult = service.addSoVanBanToCollectionIfMissing(soVanBanCollection, ...soVanBanArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const soVanBan: ISoVanBan = sampleWithRequiredData;
        const soVanBan2: ISoVanBan = sampleWithPartialData;
        expectedResult = service.addSoVanBanToCollectionIfMissing([], soVanBan, soVanBan2);
        expect(expectedResult).toEqual([soVanBan, soVanBan2]);
      });

      it('should accept null and undefined values', () => {
        const soVanBan: ISoVanBan = sampleWithRequiredData;
        expectedResult = service.addSoVanBanToCollectionIfMissing([], null, soVanBan, undefined);
        expect(expectedResult).toEqual([soVanBan]);
      });

      it('should return initial array if no SoVanBan is added', () => {
        const soVanBanCollection: ISoVanBan[] = [sampleWithRequiredData];
        expectedResult = service.addSoVanBanToCollectionIfMissing(soVanBanCollection, undefined, null);
        expect(expectedResult).toEqual(soVanBanCollection);
      });
    });

    describe('compareSoVanBan', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareSoVanBan(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 14145 };
        const entity2 = null;

        const compareResult1 = service.compareSoVanBan(entity1, entity2);
        const compareResult2 = service.compareSoVanBan(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 14145 };
        const entity2 = { id: 18000 };

        const compareResult1 = service.compareSoVanBan(entity1, entity2);
        const compareResult2 = service.compareSoVanBan(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 14145 };
        const entity2 = { id: 14145 };

        const compareResult1 = service.compareSoVanBan(entity1, entity2);
        const compareResult2 = service.compareSoVanBan(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
