import {Component, inject} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {AsyncPipe} from '@angular/common';
import {Customer, CustomerListState} from '../model/customer.model';
import {RequestStatus} from '../model/account.model';
import {catchError, map, Observable, of} from 'rxjs';
import {LoadingService} from '../services/loading';

@Component({
  imports: [AsyncPipe],
  selector: 'app-customers',
  styleUrl: './customers.css',
  templateUrl: './customers.html',
})
export class Customers {
  private http = inject(HttpClient);
  public loadingService = inject(LoadingService);

  customers$: Observable<CustomerListState> = this.http.get<Customer[]>(
    "http://localhost:9999/CUSTOMER-SERVICE/customers"
  ).pipe(
    map(resp => {
      return {customers: resp, status: RequestStatus.SUCCESS}
    }),
    catchError(err => {
      return of({
        status: RequestStatus.ERROR,
        errorMessage: err.statusText
      })
    })
  );

  protected readonly RequestStatus = RequestStatus;
}
