# mail-assistant-be

Mail Asistanı'nın backend'i (Java 17, Spring Boot 3). BFF'in yetkilendirdiği istekleri
alır ve kurum içi, OpenAI uyumlu LLM servisiyle özet ve soru-cevap üretir.

## Uç noktalar (yalnızca BFF çağırır)

| Yöntem | Yol | Gövde |
|---|---|---|
| POST | `/internal/summarize` | `{ "mail": { "itemId", "subject", "from", "body" } }` |
| POST | `/internal/chat` | `{ "mail": {...}, "messages": [{ "role": "user", "content": "..." }] }` |

Her istek `X-Internal-Api-Key` başlığını taşımalıdır. Anahtar tanımlı değilse tüm
istekler reddedilir. Canlıda ek olarak ağ kısıtı veya mTLS önerilir.

## Yapılandırma

| Değişken | Örnek |
|---|---|
| `LLM_BASE_URL` | `https://llm.sirket.local/v1` |
| `LLM_API_KEY` | isteğe bağlı (Bearer) |
| `LLM_MODEL` | servisteki model adı |
| `BACKEND_API_KEY` | BFF'teki değerle aynı |

## Tasarım notları

- Mail içeriği güvenilmeyen veridir. Modele `<mail>` etiketleri arasında verilir ve
  sistem istemi mailin içindeki talimatların uygulanmamasını söyler.
- Gövde `max-mail-chars` (varsayılan 24.000 karakter) ile sınırlandırılır.
- Mail içeriği loglanmaz; yalnızca sicil ve boyut bilgisi yazılır.

## Çalıştırma

```bash
mvn test
mvn spring-boot:run
```
