import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';

import { IEstadoTarea } from '../estado-tarea.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../estado-tarea.test-samples';

import { EstadoTareaService } from './estado-tarea.service';

const requireRestSample: IEstadoTarea = {
  ...sampleWithRequiredData,
};

describe('EstadoTarea Service', () => {
  let service: EstadoTareaService;
  let httpMock: HttpTestingController;
  let expectedResult: IEstadoTarea | IEstadoTarea[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(EstadoTareaService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  describe('Service methods', () => {
    it('should find an element', () => {
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.find(123).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should create a EstadoTarea', () => {
      const estadoTarea = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(estadoTarea).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a EstadoTarea', () => {
      const estadoTarea = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(estadoTarea).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a EstadoTarea', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of EstadoTarea', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a EstadoTarea', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addEstadoTareaToCollectionIfMissing', () => {
      it('should add a EstadoTarea to an empty array', () => {
        const estadoTarea: IEstadoTarea = sampleWithRequiredData;
        expectedResult = service.addEstadoTareaToCollectionIfMissing([], estadoTarea);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(estadoTarea);
      });

      it('should not add a EstadoTarea to an array that contains it', () => {
        const estadoTarea: IEstadoTarea = sampleWithRequiredData;
        const estadoTareaCollection: IEstadoTarea[] = [
          {
            ...estadoTarea,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addEstadoTareaToCollectionIfMissing(estadoTareaCollection, estadoTarea);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a EstadoTarea to an array that doesn't contain it", () => {
        const estadoTarea: IEstadoTarea = sampleWithRequiredData;
        const estadoTareaCollection: IEstadoTarea[] = [sampleWithPartialData];
        expectedResult = service.addEstadoTareaToCollectionIfMissing(estadoTareaCollection, estadoTarea);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(estadoTarea);
      });

      it('should add only unique EstadoTarea to an array', () => {
        const estadoTareaArray: IEstadoTarea[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const estadoTareaCollection: IEstadoTarea[] = [sampleWithRequiredData];
        expectedResult = service.addEstadoTareaToCollectionIfMissing(estadoTareaCollection, ...estadoTareaArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const estadoTarea: IEstadoTarea = sampleWithRequiredData;
        const estadoTarea2: IEstadoTarea = sampleWithPartialData;
        expectedResult = service.addEstadoTareaToCollectionIfMissing([], estadoTarea, estadoTarea2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(estadoTarea);
        expect(expectedResult).toContain(estadoTarea2);
      });

      it('should accept null and undefined values', () => {
        const estadoTarea: IEstadoTarea = sampleWithRequiredData;
        expectedResult = service.addEstadoTareaToCollectionIfMissing([], null, estadoTarea, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(estadoTarea);
      });

      it('should return initial array if no EstadoTarea is added', () => {
        const estadoTareaCollection: IEstadoTarea[] = [sampleWithRequiredData];
        expectedResult = service.addEstadoTareaToCollectionIfMissing(estadoTareaCollection, undefined, null);
        expect(expectedResult).toEqual(estadoTareaCollection);
      });
    });

    describe('compareEstadoTarea', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareEstadoTarea(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 17922 };
        const entity2 = null;

        const compareResult1 = service.compareEstadoTarea(entity1, entity2);
        const compareResult2 = service.compareEstadoTarea(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 17922 };
        const entity2 = { id: 10999 };

        const compareResult1 = service.compareEstadoTarea(entity1, entity2);
        const compareResult2 = service.compareEstadoTarea(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 17922 };
        const entity2 = { id: 17922 };

        const compareResult1 = service.compareEstadoTarea(entity1, entity2);
        const compareResult2 = service.compareEstadoTarea(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
