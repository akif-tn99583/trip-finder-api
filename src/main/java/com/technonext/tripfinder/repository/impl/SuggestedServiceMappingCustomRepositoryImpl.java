package com.technonext.tripfinder.repository.impl;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.technonext.tripfinder.enam.*;
import com.technonext.tripfinder.model.entity.QSuggestedServiceMapping;
import com.technonext.tripfinder.model.entity.SuggestedServiceMapping;
import com.technonext.tripfinder.repository.SuggestedServiceMappingCustomRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class SuggestedServiceMappingCustomRepositoryImpl implements SuggestedServiceMappingCustomRepository {

    private final JPAQueryFactory queryFactory;

    @Override
    public List<SuggestedServiceMapping> search(
            List<ServiceType> serviceTypeList,
            List<ServiceOption> serviceOptionList,
            List<BookingType> bookingTypeList,
            List<ScheduleType> scheduleTypeList,
            List<ServiceCategory> serviceCategoryList,
            List<TripType> tripTypeList) {
        QSuggestedServiceMapping ssm = QSuggestedServiceMapping.suggestedServiceMapping;

        BooleanBuilder builder = new BooleanBuilder();

        if (serviceTypeList != null) {
            builder.and(ssm.serviceType.in(serviceTypeList));
        }

        if (serviceOptionList != null) {
            builder.and(ssm.serviceOption.in(serviceOptionList));
        }

        if (bookingTypeList != null) {
            builder.and(ssm.bookingType.in(bookingTypeList));
        }

        if (scheduleTypeList != null) {
            builder.and(ssm.scheduleType.in(scheduleTypeList));
        }

        if (serviceCategoryList != null) {
            builder.and(ssm.serviceCategory.in(serviceCategoryList));
        }

        if (tripTypeList != null) {
            builder.and(ssm.tripType.in(tripTypeList));
        }

        return queryFactory
                .selectFrom(ssm)
                .where(builder)
                .fetch();
    }


    @Override
    public Long countSearch(
            List<ServiceType> serviceTypeList,
            List<ServiceOption> serviceOptionList,
            List<BookingType> bookingTypeList,
            List<ScheduleType> scheduleTypeList,
            List<ServiceCategory> serviceCategoryList,
            List<TripType> tripTypeList) {

        QSuggestedServiceMapping ssm = QSuggestedServiceMapping.suggestedServiceMapping;
        BooleanBuilder builder = new BooleanBuilder();

        if (serviceTypeList != null) {
            builder.and(ssm.serviceType.in(serviceTypeList));
        }
        if (serviceOptionList != null) {
            builder.and(ssm.serviceOption.in(serviceOptionList));
        }
        if (bookingTypeList != null) {
            builder.and(ssm.bookingType.in(bookingTypeList));
        }
        if (scheduleTypeList != null) {
            builder.and(ssm.scheduleType.in(scheduleTypeList));
        }
        if (serviceCategoryList != null) {
            builder.and(ssm.serviceCategory.in(serviceCategoryList));
        }
        if (tripTypeList != null) {
            builder.and(ssm.tripType.in(tripTypeList));
        }

        return queryFactory
                .select(ssm.count())
                .from(ssm)
                .where(builder)
                .fetchOne();
    }


    @Override
    public void deleteMatchedSuggestedServiceMapping(
            ServiceType serviceType,
            ServiceOption serviceOption,
            BookingType bookingType,
            ScheduleType scheduleType,
            ServiceCategory serviceCategory,
            TripType tripType) {

        QSuggestedServiceMapping ssm = QSuggestedServiceMapping.suggestedServiceMapping;
        BooleanBuilder builder = new BooleanBuilder();

        if (serviceType != null) {
            builder.and(ssm.serviceType.eq(serviceType));
        }
        if (serviceOption != null) {
            builder.and(ssm.serviceOption.eq(serviceOption));
        }
        if (bookingType != null) {
            builder.and(ssm.bookingType.eq(bookingType));
        }
        if (scheduleType != null) {
            builder.and(ssm.scheduleType.eq(scheduleType));
        }
        if (serviceCategory != null) {
            builder.and(ssm.serviceCategory.eq(serviceCategory));
        }
        if (tripType != null) {
            builder.and(ssm.tripType.eq(tripType));
        }

        queryFactory
                .delete(ssm)
                .where(builder)
                .execute();
    }
}
