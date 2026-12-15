import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { IDonVi } from '../don-vi.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../don-vi.test-samples';

import { DonViService } from './don-vi.service';

const requireRestSample: IDonVi = {
  ...sampleWithRequiredData,
};

describe('DonVi Service', () => {
  let service: DonViService;
  let httpMock: HttpTestingController;
  let expectedResult: IDonVi | IDonVi[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(DonViService);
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

    it('should create a DonVi', () => {
      const donVi = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(donVi).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a DonVi', () => {
      const donVi = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(donVi).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a DonVi', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of DonVi', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a DonVi', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests).toHaveLength(1);
    });

    describe('addDonViToCollectionIfMissing', () => {
      it('should add a DonVi to an empty array', () => {
        const donVi: IDonVi = sampleWithRequiredData;
        expectedResult = service.addDonViToCollectionIfMissing([], donVi);
        expect(expectedResult).toEqual([donVi]);
      });

      it('should not add a DonVi to an array that contains it', () => {
        const donVi: IDonVi = sampleWithRequiredData;
        const donViCollection: IDonVi[] = [
          {
            ...donVi,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addDonViToCollectionIfMissing(donViCollection, donVi);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a DonVi to an array that doesn't contain it", () => {
        const donVi: IDonVi = sampleWithRequiredData;
        const donViCollection: IDonVi[] = [sampleWithPartialData];
        expectedResult = service.addDonViToCollectionIfMissing(donViCollection, donVi);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(donVi);
      });

      it('should add only unique DonVi to an array', () => {
        const donViArray: IDonVi[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const donViCollection: IDonVi[] = [sampleWithRequiredData];
        expectedResult = service.addDonViToCollectionIfMissing(donViCollection, ...donViArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const donVi: IDonVi = sampleWithRequiredData;
        const donVi2: IDonVi = sampleWithPartialData;
        expectedResult = service.addDonViToCollectionIfMissing([], donVi, donVi2);
        expect(expectedResult).toEqual([donVi, donVi2]);
      });

      it('should accept null and undefined values', () => {
        const donVi: IDonVi = sampleWithRequiredData;
        expectedResult = service.addDonViToCollectionIfMissing([], null, donVi, undefined);
        expect(expectedResult).toEqual([donVi]);
      });

      it('should return initial array if no DonVi is added', () => {
        const donViCollection: IDonVi[] = [sampleWithRequiredData];
        expectedResult = service.addDonViToCollectionIfMissing(donViCollection, undefined, null);
        expect(expectedResult).toEqual(donViCollection);
      });
    });

    describe('compareDonVi', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareDonVi(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 7409 };
        const entity2 = null;

        const compareResult1 = service.compareDonVi(entity1, entity2);
        const compareResult2 = service.compareDonVi(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 7409 };
        const entity2 = { id: 26637 };

        const compareResult1 = service.compareDonVi(entity1, entity2);
        const compareResult2 = service.compareDonVi(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 7409 };
        const entity2 = { id: 7409 };

        const compareResult1 = service.compareDonVi(entity1, entity2);
        const compareResult2 = service.compareDonVi(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
