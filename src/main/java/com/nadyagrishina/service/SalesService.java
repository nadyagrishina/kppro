package com.nadyagrishina.service;

import com.nadyagrishina.dto.CustomerDto;
import com.nadyagrishina.dto.OrderDto;
import com.nadyagrishina.dto.OrderRequest;
import com.nadyagrishina.dto.RevenueDto;

import java.time.YearMonth;
import java.util.List;

public interface SalesService {
    List<CustomerDto> customers();

    List<OrderDto> orders();

    void save(CustomerDto c);

    long accept(OrderRequest request);

    void change(long id, String next);

    List<RevenueDto> report(YearMonth month);

    CustomerDto findCustomerById(long id);
}
