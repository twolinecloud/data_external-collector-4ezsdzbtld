package egovframework.external.publicdata.source;

/**
 * 메타빌드 ESB 경유 {@link ExternalApiPort} 구현체의 표지 인터페이스. {@link RoutingExternalApiPort}가 operation별
 * 모드가 {@code esb}일 때 이 빈({@link HttpEsbExternalApiAdapter})으로 보낸다.
 */
public interface EsbExternalApiPort extends ExternalApiPort {
}
