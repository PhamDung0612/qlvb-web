import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { IDonViNhan } from '../don-vi-nhan.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../don-vi-nhan.test-samples';

import { DonViNhanService, RestDonViNhan } from './don-vi-nhan.service';

const requireRestSample: RestDonViNhan = {
  ...sampleWithRequiredData,
  ngayGui: sampleWithRequiredData.ngayGui?.toJSON(),
  ngayNhan: sampleWithRequiredData.ngayNhan?.toJSON(),
};

describe('DonViNhan Service', () => {
  let service: DonViNhanService;
  let httpMock: HttpTestingController;
  let expectedResult: IDonViNhan | IDonViNhan[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(DonViNhanService);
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

    it('should create a DonViNhan', () => {
      const donViNhan = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(donViNhan).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a DonViNhan', () => {
      const donViNhan = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(donViNhan).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a DonViNhan', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of DonViNhan', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a DonViNhan', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests).toHaveLength(1);
    });

    describe('addDonViNhanToCollectionIfMissing', () => {
      it('should add a DonViNhan to an empty array', () => {
        const donViNhan: IDonViNhan = sampleWithRequiredData;
        expectedResult = service.addDonViNhanToCollectionIfMissing([], donViNhan);
        expect(expectedResult).toEqual([donViNhan]);
      });

      it('should not add a DonViNhan to an array that contains it', () => {
        const donViNhan: IDonViNhan = sampleWithRequiredData;
        const donViNhanCollection: IDonViNhan[] = [
          {
            ...donViNhan,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addDonViNhanToCollectionIfMissing(donViNhanCollection, donViNhan);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a DonViNhan to an array that doesn't contain it", () => {
        const donViNhan: IDonViNhan = sampleWithRequiredData;
        const donViNhanCollection: IDonViNhan[] = [sampleWithPartialData];
        expectedResult = service.addDonViNhanToCollectionIfMissing(donViNhanCollection, donViNhan);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(donViNhan);
      });

      it('should add only unique DonViNhan to an array', () => {
        const donViNhanArray: IDonViNhan[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const donViNhanCollection: IDonViNhan[] = [sampleWithRequiredData];
        expectedResult = service.addDonViNhanToCollectionIfMissing(donViNhanCollection, ...donViNhanArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const donViNhan: IDonViNhan = sampleWithRequiredData;
        const donViNhan2: IDonViNhan = sampleWithPartialData;
        expectedResult = service.addDonViNhanToCollectionIfMissing([], donViNhan, donViNhan2);
        expect(expectedResult).toEqual([donViNhan, donViNhan2]);
      });

      it('should accept null and undefined values', () => {
        const donViNhan: IDonViNhan = sampleWithRequiredData;
        expectedResult = service.addDonViNhanToCollectionIfMissing([], null, donViNhan, undefined);
        expect(expectedResult).toEqual([donViNhan]);
      });

      it('should return initial array if no DonViNhan is added', () => {
        const donViNhanCollection: IDonViNhan[] = [sampleWithRequiredData];
        expectedResult = service.addDonViNhanToCollectionIfMissing(donViNhanCollection, undefined, null);
        expect(expectedResult).toEqual(donViNhanCollection);
      });
    });

    describe('compareDonViNhan', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareDonViNhan(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 4612 };
        const entity2 = null;

        const compareResult1 = service.compareDonViNhan(entity1, entity2);
        const compareResult2 = service.compareDonViNhan(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 4612 };
        const entity2 = { id: 24925 };

        const compareResult1 = service.compareDonViNhan(entity1, entity2);
        const compareResult2 = service.compareDonViNhan(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 4612 };
        const entity2 = { id: 4612 };

        const compareResult1 = service.compareDonViNhan(entity1, entity2);
        const compareResult2 = service.compareDonViNhan(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
