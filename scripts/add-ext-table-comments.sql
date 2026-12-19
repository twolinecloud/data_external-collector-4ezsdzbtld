-- 외부데이터 수집 테이블 13개 테이블·컬럼 코멘트 (2026-12-19)
--   이 테이블들은 DDL 파일 없이 DB 에 직접 만들어져 코멘트가 전혀 없었다(docs/handover.md 참조). 코멘트만 추가, 구조·데이터 변경 없음.
--   근거: 적재·정제 코드(loader/mapper/cleanser)의 API 필드→컬럼 매핑, 기상청·에어코리아 공식 필드 의미, 개발 DB 실제 값.
--   여러 번 실행해도 결과 같음. 테이블 소유자가 kcais 라 앱 계정으로 실행 가능.
-- 실행: PGOPTIONS='-c search_path=kcais' psql -v ON_ERROR_STOP=1 -f scripts/add-ext-table-comments.sql
--   폐쇄망: airgap/sql/00-init-schema.sql 에 같은 내용이 들어 있어 기동 때 자동 적용.

-- external-collector 소유 tb_ext_* 13개 테이블 코멘트

-- =====================================================================
-- tb_ext_weather_facility
-- =====================================================================
COMMENT ON TABLE kcais.tb_ext_weather_facility IS '외부데이터 수집 대상 교정기관 마스터(위치·예보격자)';
COMMENT ON COLUMN kcais.tb_ext_weather_facility.facility_id IS '교정기관코드(PK, tb_dim_instt.corr_instt_cd와 동일)';
COMMENT ON COLUMN kcais.tb_ext_weather_facility.facility_nm IS '교정기관명';
COMMENT ON COLUMN kcais.tb_ext_weather_facility.sido_nm IS '소재지 시도명';
COMMENT ON COLUMN kcais.tb_ext_weather_facility.sigungu_nm IS '소재지 시군구명';
COMMENT ON COLUMN kcais.tb_ext_weather_facility.nx IS '기상청 예보 격자 X(위경도 변환값)';
COMMENT ON COLUMN kcais.tb_ext_weather_facility.ny IS '기상청 예보 격자 Y(위경도 변환값)';
COMMENT ON COLUMN kcais.tb_ext_weather_facility.reg_dtm IS '등록 일시(DB now() 기본값)';
COMMENT ON COLUMN kcais.tb_ext_weather_facility.mod_dtm IS '수정 일시(upsert 갱신 시 now())';
COMMENT ON COLUMN kcais.tb_ext_weather_facility.lat IS '위도(WGS84)';
COMMENT ON COLUMN kcais.tb_ext_weather_facility.lon IS '경도(WGS84)';

-- =====================================================================
-- tb_ext_weather_ncst
-- =====================================================================
COMMENT ON TABLE kcais.tb_ext_weather_ncst IS '기상청 초단기실황(교정기관×관측시각)';
COMMENT ON COLUMN kcais.tb_ext_weather_ncst.weather_ncst_id IS 'PK, 최초 적재 시 앱 생성 ULID(26자)';
COMMENT ON COLUMN kcais.tb_ext_weather_ncst.facility_id IS '교정기관코드(tb_ext_weather_facility.facility_id)';
COMMENT ON COLUMN kcais.tb_ext_weather_ncst.nx IS '예보 격자 X';
COMMENT ON COLUMN kcais.tb_ext_weather_ncst.ny IS '예보 격자 Y';
COMMENT ON COLUMN kcais.tb_ext_weather_ncst.base_dtm IS '관측 기준시각(baseDate+baseTime)';
COMMENT ON COLUMN kcais.tb_ext_weather_ncst.t1h IS '기온(T1H, ℃)';
COMMENT ON COLUMN kcais.tb_ext_weather_ncst.rn1 IS '1시간 강수량(RN1, mm)';
COMMENT ON COLUMN kcais.tb_ext_weather_ncst.reh IS '습도(REH, %)';
COMMENT ON COLUMN kcais.tb_ext_weather_ncst.pty IS '강수형태(PTY): 0 없음 / 1 비 / 2 비/눈 / 3 눈 / 5 빗방울 / 6 빗방울눈날림 / 7 눈날림';
COMMENT ON COLUMN kcais.tb_ext_weather_ncst.vec IS '풍향(VEC, deg)';
COMMENT ON COLUMN kcais.tb_ext_weather_ncst.wsd IS '풍속(WSD, m/s)';
COMMENT ON COLUMN kcais.tb_ext_weather_ncst.uuu IS '동서바람성분(UUU, m/s, 동쪽 +)';
COMMENT ON COLUMN kcais.tb_ext_weather_ncst.vvv IS '남북바람성분(VVV, m/s, 북쪽 +)';
COMMENT ON COLUMN kcais.tb_ext_weather_ncst.operation_key IS '수집 오퍼레이션 키(kma-village-forecast-ultra-srt-ncst)';
COMMENT ON COLUMN kcais.tb_ext_weather_ncst.collect_dtm IS '수집 일시(KST, 재적재 시 갱신)';
COMMENT ON COLUMN kcais.tb_ext_weather_ncst.cleanse_dtm IS '정제 일시(KST, 재적재 시 갱신)';
COMMENT ON COLUMN kcais.tb_ext_weather_ncst.reg_dtm IS '최초 적재 일시(DB now() 기본값, 보존기간 삭제 기준)';
COMMENT ON COLUMN kcais.tb_ext_weather_ncst.sens_temp IS '체감온도(℃, 기상청 공식 계산값: 5~9월 기온·습도, 10~4월 기온·풍속, 산출조건 밖이면 NULL)';

-- =====================================================================
-- tb_ext_weather_ultra_fcst
-- =====================================================================
COMMENT ON TABLE kcais.tb_ext_weather_ultra_fcst IS '기상청 초단기예보(교정기관×발표시각×예보시각)';
COMMENT ON COLUMN kcais.tb_ext_weather_ultra_fcst.weather_ultra_fcst_id IS 'PK, 최초 적재 시 앱 생성 ULID(26자)';
COMMENT ON COLUMN kcais.tb_ext_weather_ultra_fcst.facility_id IS '교정기관코드(tb_ext_weather_facility.facility_id)';
COMMENT ON COLUMN kcais.tb_ext_weather_ultra_fcst.nx IS '예보 격자 X';
COMMENT ON COLUMN kcais.tb_ext_weather_ultra_fcst.ny IS '예보 격자 Y';
COMMENT ON COLUMN kcais.tb_ext_weather_ultra_fcst.base_dtm IS '발표시각(baseDate+baseTime)';
COMMENT ON COLUMN kcais.tb_ext_weather_ultra_fcst.fcst_dtm IS '예보 대상시각(fcstDate+fcstTime)';
COMMENT ON COLUMN kcais.tb_ext_weather_ultra_fcst.t1h IS '기온(T1H, ℃)';
COMMENT ON COLUMN kcais.tb_ext_weather_ultra_fcst.rn1 IS '1시간 강수량(RN1, 범주 문자열 예: 강수없음/1mm 미만/1.0mm)';
COMMENT ON COLUMN kcais.tb_ext_weather_ultra_fcst.sky IS '하늘상태(SKY): 1 맑음 / 3 구름많음 / 4 흐림';
COMMENT ON COLUMN kcais.tb_ext_weather_ultra_fcst.uuu IS '동서바람성분(UUU, m/s, 동쪽 +)';
COMMENT ON COLUMN kcais.tb_ext_weather_ultra_fcst.vvv IS '남북바람성분(VVV, m/s, 북쪽 +)';
COMMENT ON COLUMN kcais.tb_ext_weather_ultra_fcst.reh IS '습도(REH, %)';
COMMENT ON COLUMN kcais.tb_ext_weather_ultra_fcst.pty IS '강수형태(PTY): 0 없음 / 1 비 / 2 비/눈 / 3 눈 / 4 소나기 / 5 빗방울 / 6 빗방울눈날림 / 7 눈날림';
COMMENT ON COLUMN kcais.tb_ext_weather_ultra_fcst.pop IS '강수확률(POP, %)';
COMMENT ON COLUMN kcais.tb_ext_weather_ultra_fcst.lgt IS '낙뢰(LGT, kA, 0 없음)';
COMMENT ON COLUMN kcais.tb_ext_weather_ultra_fcst.vec IS '풍향(VEC, deg)';
COMMENT ON COLUMN kcais.tb_ext_weather_ultra_fcst.wsd IS '풍속(WSD, m/s)';
COMMENT ON COLUMN kcais.tb_ext_weather_ultra_fcst.operation_key IS '수집 오퍼레이션 키(kma-village-forecast-ultra-srt-fcst)';
COMMENT ON COLUMN kcais.tb_ext_weather_ultra_fcst.collect_dtm IS '수집 일시(KST, 재적재 시 갱신)';
COMMENT ON COLUMN kcais.tb_ext_weather_ultra_fcst.cleanse_dtm IS '정제 일시(KST, 재적재 시 갱신)';
COMMENT ON COLUMN kcais.tb_ext_weather_ultra_fcst.reg_dtm IS '최초 적재 일시(DB now() 기본값, 보존기간 삭제 기준)';
COMMENT ON COLUMN kcais.tb_ext_weather_ultra_fcst.sens_temp IS '체감온도(℃, 기상청 공식 계산값: 5~9월 기온·습도, 10~4월 기온·풍속, 산출조건 밖이면 NULL)';

-- =====================================================================
-- tb_ext_weather_vilage_fcst
-- =====================================================================
COMMENT ON TABLE kcais.tb_ext_weather_vilage_fcst IS '기상청 단기예보(교정기관×발표시각×예보시각)';
COMMENT ON COLUMN kcais.tb_ext_weather_vilage_fcst.weather_vilage_fcst_id IS 'PK, 최초 적재 시 앱 생성 ULID(26자)';
COMMENT ON COLUMN kcais.tb_ext_weather_vilage_fcst.facility_id IS '교정기관코드(tb_ext_weather_facility.facility_id)';
COMMENT ON COLUMN kcais.tb_ext_weather_vilage_fcst.nx IS '예보 격자 X';
COMMENT ON COLUMN kcais.tb_ext_weather_vilage_fcst.ny IS '예보 격자 Y';
COMMENT ON COLUMN kcais.tb_ext_weather_vilage_fcst.base_dtm IS '발표시각(baseDate+baseTime)';
COMMENT ON COLUMN kcais.tb_ext_weather_vilage_fcst.fcst_dtm IS '예보 대상시각(fcstDate+fcstTime)';
COMMENT ON COLUMN kcais.tb_ext_weather_vilage_fcst.pop IS '강수확률(POP, %)';
COMMENT ON COLUMN kcais.tb_ext_weather_vilage_fcst.pty IS '강수형태(PTY): 0 없음 / 1 비 / 2 비/눈 / 3 눈 / 4 소나기';
COMMENT ON COLUMN kcais.tb_ext_weather_vilage_fcst.pcp IS '1시간 강수량(PCP, 범주 문자열 예: 강수없음/1mm 미만/1.0mm)';
COMMENT ON COLUMN kcais.tb_ext_weather_vilage_fcst.reh IS '습도(REH, %)';
COMMENT ON COLUMN kcais.tb_ext_weather_vilage_fcst.sno IS '1시간 신적설(SNO, 범주 문자열 예: 적설없음/0.5cm미만/1.0cm)';
COMMENT ON COLUMN kcais.tb_ext_weather_vilage_fcst.sky IS '하늘상태(SKY): 1 맑음 / 3 구름많음 / 4 흐림';
COMMENT ON COLUMN kcais.tb_ext_weather_vilage_fcst.tmp IS '1시간 기온(TMP, ℃)';
COMMENT ON COLUMN kcais.tb_ext_weather_vilage_fcst.tmn IS '일 최저기온(TMN, ℃, 해당 시각 행에만 값)';
COMMENT ON COLUMN kcais.tb_ext_weather_vilage_fcst.tmx IS '일 최고기온(TMX, ℃, 해당 시각 행에만 값)';
COMMENT ON COLUMN kcais.tb_ext_weather_vilage_fcst.uuu IS '동서바람성분(UUU, m/s, 동쪽 +)';
COMMENT ON COLUMN kcais.tb_ext_weather_vilage_fcst.vec IS '풍향(VEC, deg)';
COMMENT ON COLUMN kcais.tb_ext_weather_vilage_fcst.vvv IS '남북바람성분(VVV, m/s, 북쪽 +)';
COMMENT ON COLUMN kcais.tb_ext_weather_vilage_fcst.wav IS '파고(WAV, M)';
COMMENT ON COLUMN kcais.tb_ext_weather_vilage_fcst.wsd IS '풍속(WSD, m/s)';
COMMENT ON COLUMN kcais.tb_ext_weather_vilage_fcst.operation_key IS '수집 오퍼레이션 키(kma-village-forecast-vilage-fcst)';
COMMENT ON COLUMN kcais.tb_ext_weather_vilage_fcst.collect_dtm IS '수집 일시(KST, 재적재 시 갱신)';
COMMENT ON COLUMN kcais.tb_ext_weather_vilage_fcst.cleanse_dtm IS '정제 일시(KST, 재적재 시 갱신)';
COMMENT ON COLUMN kcais.tb_ext_weather_vilage_fcst.reg_dtm IS '최초 적재 일시(DB now() 기본값, 보존기간 삭제 기준)';
COMMENT ON COLUMN kcais.tb_ext_weather_vilage_fcst.sens_temp IS '체감온도(℃, 기상청 공식 계산값: 5~9월 기온·습도, 10~4월 기온·풍속, 산출조건 밖이면 NULL)';

-- =====================================================================
-- tb_ext_weather_warning
-- =====================================================================
COMMENT ON TABLE kcais.tb_ext_weather_warning IS '기상청 기상특보 목록(교정기관 매칭분, 통보문×기관 단위)';
COMMENT ON COLUMN kcais.tb_ext_weather_warning.weather_warning_id IS 'PK, 적재 시 앱 생성 ULID(26자)';
COMMENT ON COLUMN kcais.tb_ext_weather_warning.stn_id IS '특보 발표 지점코드(stnId, 108 전국)';
COMMENT ON COLUMN kcais.tb_ext_weather_warning.tm_fc_dtm IS '특보 발표시각(tmFc)';
COMMENT ON COLUMN kcais.tb_ext_weather_warning.tm_seq IS '특보 발표번호(tmSeq, 월이 바뀌면 재사용)';
COMMENT ON COLUMN kcais.tb_ext_weather_warning.title IS '특보 제목(title 원문, 예: 강풍주의보 해제)';
COMMENT ON COLUMN kcais.tb_ext_weather_warning.raw_json IS '원본 특보 필드(stnId/title/tmFc/tmSeq, 통보문 t1~t7/warFc)';
COMMENT ON COLUMN kcais.tb_ext_weather_warning.operation_key IS '수집 오퍼레이션 키(kma-weather-warning-list)';
COMMENT ON COLUMN kcais.tb_ext_weather_warning.collect_dtm IS '수집 일시(KST, 같은 통보문은 최초 수집값 유지)';
COMMENT ON COLUMN kcais.tb_ext_weather_warning.cleanse_dtm IS '정제 일시(KST, 같은 통보문은 최초 정제값 유지)';
COMMENT ON COLUMN kcais.tb_ext_weather_warning.reg_dtm IS '적재 일시(DB now() 기본값, 보존기간 삭제 기준)';
COMMENT ON COLUMN kcais.tb_ext_weather_warning.facility_id IS '매칭된 교정기관코드(통보문 발효구역 기준, 기관 수만큼 행 복제)';

-- =====================================================================
-- tb_ext_asos_hourly
-- =====================================================================
COMMENT ON TABLE kcais.tb_ext_asos_hourly IS '기상청 지상관측(ASOS) 시간자료(교정기관별 최근접 지점, 안개·박무·연무 판정용)';
COMMENT ON COLUMN kcais.tb_ext_asos_hourly.asos_hourly_id IS 'PK, 최초 적재 시 앱 생성 ULID(26자)';
COMMENT ON COLUMN kcais.tb_ext_asos_hourly.facility_id IS '교정기관코드(tb_ext_weather_facility.facility_id)';
COMMENT ON COLUMN kcais.tb_ext_asos_hourly.stn_id IS '최근접 ASOS 지점번호(STN)';
COMMENT ON COLUMN kcais.tb_ext_asos_hourly.stn_nm IS 'ASOS 지점명(매핑 CSV의 영문명)';
COMMENT ON COLUMN kcais.tb_ext_asos_hourly.base_dtm IS '관측시각(TM, 정시)';
COMMENT ON COLUMN kcais.tb_ext_asos_hourly.vs IS '시정(VS, 10m 단위, 예: 580=5.8km, -9 결측)';
COMMENT ON COLUMN kcais.tb_ext_asos_hourly.hm IS '상대습도(HM, %)';
COMMENT ON COLUMN kcais.tb_ext_asos_hourly.ta IS '기온(TA, ℃)';
COMMENT ON COLUMN kcais.tb_ext_asos_hourly.ww IS '국내식 일기코드(WW)';
COMMENT ON COLUMN kcais.tb_ext_asos_hourly.wc IS 'GTS 현재일기 코드(WC, -9 결측)';
COMMENT ON COLUMN kcais.tb_ext_asos_hourly.wp IS 'GTS 과거일기 코드(WP, -9 결측)';
COMMENT ON COLUMN kcais.tb_ext_asos_hourly.ix IS '일기 포함여부(IX, 1인 지점만 일기코드 채워짐, -9 결측)';
COMMENT ON COLUMN kcais.tb_ext_asos_hourly.raw_json IS '원본 응답 46개 필드(지점 1건)';
COMMENT ON COLUMN kcais.tb_ext_asos_hourly.operation_key IS '수집 오퍼레이션 키(kma-asos-hourly)';
COMMENT ON COLUMN kcais.tb_ext_asos_hourly.collect_dtm IS '수집 일시(KST, 재적재 시 갱신)';
COMMENT ON COLUMN kcais.tb_ext_asos_hourly.cleanse_dtm IS '정제 일시(KST, 재적재 시 갱신)';
COMMENT ON COLUMN kcais.tb_ext_asos_hourly.reg_dtm IS '최초 적재 일시(DB now() 기본값, 보존기간 삭제 기준)';

-- =====================================================================
-- tb_ext_air_quality
-- =====================================================================
COMMENT ON TABLE kcais.tb_ext_air_quality IS '에어코리아 실시간 대기오염정보(교정기관별 최근접 측정소, 시간별)';
COMMENT ON COLUMN kcais.tb_ext_air_quality.air_quality_id IS 'PK, 최초 적재 시 앱 생성 ULID(26자)';
COMMENT ON COLUMN kcais.tb_ext_air_quality.facility_id IS '교정기관코드(tb_ext_weather_facility.facility_id)';
COMMENT ON COLUMN kcais.tb_ext_air_quality.station_nm IS '최근접 측정소명(stationName)';
COMMENT ON COLUMN kcais.tb_ext_air_quality.sido_nm IS '측정소 시도명(sidoName)';
COMMENT ON COLUMN kcais.tb_ext_air_quality.base_dtm IS '측정일시(dataTime)';
COMMENT ON COLUMN kcais.tb_ext_air_quality.pm10_value IS '미세먼지(PM10) 농도(㎍/㎥, 결측 ''-'')';
COMMENT ON COLUMN kcais.tb_ext_air_quality.pm10_grade IS '미세먼지 24시간 등급: 1 좋음 / 2 보통 / 3 나쁨 / 4 매우나쁨';
COMMENT ON COLUMN kcais.tb_ext_air_quality.pm10_flag IS '미세먼지 측정자료 상태정보(예: 통신장애, 정상이면 NULL)';
COMMENT ON COLUMN kcais.tb_ext_air_quality.pm25_value IS '초미세먼지(PM2.5) 농도(㎍/㎥, 결측 ''-'')';
COMMENT ON COLUMN kcais.tb_ext_air_quality.pm25_grade IS '초미세먼지 24시간 등급: 1 좋음 / 2 보통 / 3 나쁨 / 4 매우나쁨';
COMMENT ON COLUMN kcais.tb_ext_air_quality.khai_value IS '통합대기환경수치(khaiValue)';
COMMENT ON COLUMN kcais.tb_ext_air_quality.khai_grade IS '통합대기환경지수 등급: 1 좋음 / 2 보통 / 3 나쁨 / 4 매우나쁨';
COMMENT ON COLUMN kcais.tb_ext_air_quality.raw_json IS '원본 응답 필드(측정소 1건, 매칭 부가값 제외)';
COMMENT ON COLUMN kcais.tb_ext_air_quality.operation_key IS '수집 오퍼레이션 키(airkorea-realtime-measure)';
COMMENT ON COLUMN kcais.tb_ext_air_quality.collect_dtm IS '수집 일시(KST, 재적재 시 갱신)';
COMMENT ON COLUMN kcais.tb_ext_air_quality.cleanse_dtm IS '정제 일시(KST, 재적재 시 갱신)';
COMMENT ON COLUMN kcais.tb_ext_air_quality.reg_dtm IS '최초 적재 일시(DB now() 기본값, 보존기간 삭제 기준)';

-- =====================================================================
-- tb_ext_dust_forecast
-- =====================================================================
COMMENT ON TABLE kcais.tb_ext_dust_forecast IS '에어코리아 대기질 예보 PM10(교정기관×예보일, 최신 발표 1건)';
COMMENT ON COLUMN kcais.tb_ext_dust_forecast.dust_forecast_id IS 'PK, 최초 적재 시 앱 생성 ULID(26자)';
COMMENT ON COLUMN kcais.tb_ext_dust_forecast.facility_id IS '교정기관코드(tb_ext_weather_facility.facility_id)';
COMMENT ON COLUMN kcais.tb_ext_dust_forecast.inform_region IS '예보권역명(예: 서울/경기남부/영동)';
COMMENT ON COLUMN kcais.tb_ext_dust_forecast.base_dtm IS '예보 발표시각(dataTime)';
COMMENT ON COLUMN kcais.tb_ext_dust_forecast.fcst_dtm IS '예보 대상일(informData, 0시)';
COMMENT ON COLUMN kcais.tb_ext_dust_forecast.grade IS 'PM10 예보등급: 좋음 / 보통 / 나쁨 / 매우나쁨';
COMMENT ON COLUMN kcais.tb_ext_dust_forecast.inform_cause IS '발생 원인(informCause 원문)';
COMMENT ON COLUMN kcais.tb_ext_dust_forecast.raw_json IS '원본 응답 필드(informData/dataTime/grade/informCause/informOverall)';
COMMENT ON COLUMN kcais.tb_ext_dust_forecast.operation_key IS '수집 오퍼레이션 키(airkorea-dust-forecast)';
COMMENT ON COLUMN kcais.tb_ext_dust_forecast.collect_dtm IS '수집 일시(KST, 재적재 시 갱신)';
COMMENT ON COLUMN kcais.tb_ext_dust_forecast.cleanse_dtm IS '정제 일시(KST, 재적재 시 갱신)';
COMMENT ON COLUMN kcais.tb_ext_dust_forecast.reg_dtm IS '최초 적재 일시(DB now() 기본값, 보존기간 삭제 기준)';

-- =====================================================================
-- tb_ext_living_uv_idx
-- =====================================================================
COMMENT ON TABLE kcais.tb_ext_living_uv_idx IS '기상청 생활기상지수 자외선지수(교정기관×발표시각×예보시각)';
COMMENT ON COLUMN kcais.tb_ext_living_uv_idx.living_uv_idx_id IS 'PK, 최초 적재 시 앱 생성 ULID(26자)';
COMMENT ON COLUMN kcais.tb_ext_living_uv_idx.facility_id IS '교정기관코드(tb_ext_weather_facility.facility_id)';
COMMENT ON COLUMN kcais.tb_ext_living_uv_idx.area_no IS '지점코드(areaNo, 시도 단위 10자리 행정구역코드, 예: 1100000000 서울)';
COMMENT ON COLUMN kcais.tb_ext_living_uv_idx.idx_code IS '지수 코드(code 원문, A07_2)';
COMMENT ON COLUMN kcais.tb_ext_living_uv_idx.base_dtm IS '발표시각(date, 3시간 간격)';
COMMENT ON COLUMN kcais.tb_ext_living_uv_idx.fcst_dtm IS '예보시각(발표시각 + h0~h75 오프셋)';
COMMENT ON COLUMN kcais.tb_ext_living_uv_idx.idx_value IS '자외선지수: 0~2 낮음 / 3~5 보통 / 6~7 높음 / 8~10 매우높음 / 11 이상 위험';
COMMENT ON COLUMN kcais.tb_ext_living_uv_idx.operation_key IS '수집 오퍼레이션 키(kma-living-uv-idx)';
COMMENT ON COLUMN kcais.tb_ext_living_uv_idx.collect_dtm IS '수집 일시(KST, 재적재 시 갱신)';
COMMENT ON COLUMN kcais.tb_ext_living_uv_idx.cleanse_dtm IS '정제 일시(KST, 재적재 시 갱신)';
COMMENT ON COLUMN kcais.tb_ext_living_uv_idx.reg_dtm IS '최초 적재 일시(DB now() 기본값, 보존기간 삭제 기준)';

-- =====================================================================
-- tb_ext_living_air_diffusion_idx
-- =====================================================================
COMMENT ON TABLE kcais.tb_ext_living_air_diffusion_idx IS '기상청 생활기상지수 대기정체지수(교정기관×발표시각×예보시각)';
COMMENT ON COLUMN kcais.tb_ext_living_air_diffusion_idx.living_air_diffusion_idx_id IS 'PK, 최초 적재 시 앱 생성 ULID(26자)';
COMMENT ON COLUMN kcais.tb_ext_living_air_diffusion_idx.facility_id IS '교정기관코드(tb_ext_weather_facility.facility_id)';
COMMENT ON COLUMN kcais.tb_ext_living_air_diffusion_idx.area_no IS '지점코드(areaNo, 시도 단위 10자리 행정구역코드, 예: 1100000000 서울)';
COMMENT ON COLUMN kcais.tb_ext_living_air_diffusion_idx.idx_code IS '지수 코드(code 원문, A09)';
COMMENT ON COLUMN kcais.tb_ext_living_air_diffusion_idx.base_dtm IS '발표시각(date, 3시간 간격)';
COMMENT ON COLUMN kcais.tb_ext_living_air_diffusion_idx.fcst_dtm IS '예보시각(발표시각 + h3~h78 오프셋)';
COMMENT ON COLUMN kcais.tb_ext_living_air_diffusion_idx.idx_value IS '대기정체지수: 25 낮음 / 50 보통 / 75 높음 / 100 매우높음';
COMMENT ON COLUMN kcais.tb_ext_living_air_diffusion_idx.operation_key IS '수집 오퍼레이션 키(kma-living-air-diffusion-idx)';
COMMENT ON COLUMN kcais.tb_ext_living_air_diffusion_idx.collect_dtm IS '수집 일시(KST, 재적재 시 갱신)';
COMMENT ON COLUMN kcais.tb_ext_living_air_diffusion_idx.cleanse_dtm IS '정제 일시(KST, 재적재 시 갱신)';
COMMENT ON COLUMN kcais.tb_ext_living_air_diffusion_idx.reg_dtm IS '최초 적재 일시(DB now() 기본값, 보존기간 삭제 기준)';

-- =====================================================================
-- tb_ext_disaster_msg
-- =====================================================================
COMMENT ON TABLE kcais.tb_ext_disaster_msg IS '행정안전부 긴급재난문자(교정기관 소재지 매칭분만, 문자×기관 단위)';
COMMENT ON COLUMN kcais.tb_ext_disaster_msg.disaster_msg_id IS 'PK, 최초 적재 시 앱 생성 ULID(26자)';
COMMENT ON COLUMN kcais.tb_ext_disaster_msg.sn IS '재난문자 일련번호(SN)';
COMMENT ON COLUMN kcais.tb_ext_disaster_msg.facility_id IS '매칭된 교정기관코드(tb_ext_weather_facility.facility_id)';
COMMENT ON COLUMN kcais.tb_ext_disaster_msg.matched_region_nm IS '이 기관을 매칭시킨 수신지역 조각(RCPTN_RGN_NM 중 1개)';
COMMENT ON COLUMN kcais.tb_ext_disaster_msg.crt_dtm IS '문자 생성일시(CRT_DT)';
COMMENT ON COLUMN kcais.tb_ext_disaster_msg.msg_cn IS '문자 내용(MSG_CN)';
COMMENT ON COLUMN kcais.tb_ext_disaster_msg.emrg_step_nm IS '긴급단계명(EMRG_STEP_NM, 예: 안전안내/긴급재난)';
COMMENT ON COLUMN kcais.tb_ext_disaster_msg.dst_se_nm IS '재해구분명(DST_SE_NM, 예: 폭염/호우/화재)';
COMMENT ON COLUMN kcais.tb_ext_disaster_msg.rcptn_rgn_nm_raw IS '수신지역명 원문(RCPTN_RGN_NM, 쉼표 구분 전체)';
COMMENT ON COLUMN kcais.tb_ext_disaster_msg.reg_de IS '등록일시 원문(REG_YMD, 예: 2026/08/24 20:00:40.000000000)';
COMMENT ON COLUMN kcais.tb_ext_disaster_msg.mdfcn_de IS '수정일시 원문(MDFCN_YMD)';
COMMENT ON COLUMN kcais.tb_ext_disaster_msg.operation_key IS '수집 오퍼레이션 키(safetydata-disaster-msg-list)';
COMMENT ON COLUMN kcais.tb_ext_disaster_msg.collect_dtm IS '수집 일시(KST, 재적재 시 갱신)';
COMMENT ON COLUMN kcais.tb_ext_disaster_msg.cleanse_dtm IS '정제 일시(KST, 재적재 시 갱신)';
COMMENT ON COLUMN kcais.tb_ext_disaster_msg.reg_dtm IS '최초 적재 일시(DB now() 기본값, 보존기간 삭제 기준)';

-- =====================================================================
-- tb_ext_facility_review_queue
-- =====================================================================
COMMENT ON TABLE kcais.tb_ext_facility_review_queue IS '교정기관 목록 변경 검토 큐(tb_dim_instt 대조 결과)';
COMMENT ON COLUMN kcais.tb_ext_facility_review_queue.review_id IS 'PK, 등록 시 앱 생성 ULID(26자)';
COMMENT ON COLUMN kcais.tb_ext_facility_review_queue.facility_id IS '대상 교정기관코드(tb_dim_instt.corr_instt_cd)';
COMMENT ON COLUMN kcais.tb_ext_facility_review_queue.facility_nm IS '대상 교정기관명';
COMMENT ON COLUMN kcais.tb_ext_facility_review_queue.change_type IS '변경유형: NEW 신규(tb_dim_instt에만 있음) / REMOVED 제외검토(tb_dim_instt에서 빠지거나 use_yn=N)';
COMMENT ON COLUMN kcais.tb_ext_facility_review_queue.detail IS '변경 상세(지오코딩 결과·조치 안내 문구)';
COMMENT ON COLUMN kcais.tb_ext_facility_review_queue.status IS '처리상태: PENDING 대기 / RESOLVED 승인 반영 / IGNORED 무시';
COMMENT ON COLUMN kcais.tb_ext_facility_review_queue.detected_dtm IS '감지 일시(등록 시 now())';
COMMENT ON COLUMN kcais.tb_ext_facility_review_queue.resolved_dtm IS '처리 일시(승인·무시 시 now())';
COMMENT ON COLUMN kcais.tb_ext_facility_review_queue.address IS '기관 주소(tb_dim_instt.dtladr, NEW만)';
COMMENT ON COLUMN kcais.tb_ext_facility_review_queue.proposed_lat IS '제안 위도(VWorld 지오코딩, WGS84)';
COMMENT ON COLUMN kcais.tb_ext_facility_review_queue.proposed_lon IS '제안 경도(VWorld 지오코딩, WGS84)';
COMMENT ON COLUMN kcais.tb_ext_facility_review_queue.proposed_nx IS '제안 예보 격자 X(제안 좌표 변환값)';
COMMENT ON COLUMN kcais.tb_ext_facility_review_queue.proposed_ny IS '제안 예보 격자 Y(제안 좌표 변환값)';
COMMENT ON COLUMN kcais.tb_ext_facility_review_queue.proposed_sido_nm IS '제안 시도명(VWorld level1)';
COMMENT ON COLUMN kcais.tb_ext_facility_review_queue.proposed_sigungu_nm IS '제안 시군구명(VWorld level2)';
COMMENT ON COLUMN kcais.tb_ext_facility_review_queue.geocode_status IS '지오코딩 결과: SUCCESS 성공 / NOT_FOUND 주소 없음 / FAILED 호출·응답 오류(REMOVED는 NULL)';
COMMENT ON COLUMN kcais.tb_ext_facility_review_queue.geocode_source IS '지오코딩 출처: vworld_addr VWorld 도로명주소(성공 시만)';

-- =====================================================================
-- tb_ext_law_target
-- =====================================================================
COMMENT ON TABLE kcais.tb_ext_law_target IS '법제처 법령·행정규칙 수집 대상 목록';
COMMENT ON COLUMN kcais.tb_ext_law_target.law_id IS '법령ID 또는 행정규칙ID(법제처, 개정돼도 고정)';
COMMENT ON COLUMN kcais.tb_ext_law_target.law_nm IS '법령·행정규칙명(수집 시 이 명칭으로 현행 조회)';
COMMENT ON COLUMN kcais.tb_ext_law_target.mst IS '법령일련번호 또는 행정규칙일련번호(MST, 목록 등록 시점 버전, 참고용)';
COMMENT ON COLUMN kcais.tb_ext_law_target.law_type_cd IS '법령 종류명(예: 법률/대통령령/법무부령, 행정규칙은 훈령/예규)';
COMMENT ON COLUMN kcais.tb_ext_law_target.ministry_nm IS '소관부처명';
COMMENT ON COLUMN kcais.tb_ext_law_target.promulgation_de IS '공포일자(YYYYMMDD, 행정규칙은 발령일자)'; -- 확인필요
COMMENT ON COLUMN kcais.tb_ext_law_target.effective_de IS '시행일자(YYYYMMDD, 도래 전이면 수집 제외)';
COMMENT ON COLUMN kcais.tb_ext_law_target.active_yn IS '사용여부: Y 수집 대상 / N 수집 중지';
COMMENT ON COLUMN kcais.tb_ext_law_target.reg_dtm IS '등록 일시(DB now() 기본값)';
COMMENT ON COLUMN kcais.tb_ext_law_target.doc_type_cd IS '문서구분: LAW 법령 / ADMIN_RULE 행정규칙';
