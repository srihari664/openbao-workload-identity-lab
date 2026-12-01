# Local workload image shell; credentials are acquired in a later verified milestone.
FROM python:3.13-slim
ENV PYTHONDONTWRITEBYTECODE=1 PYTHONUNBUFFERED=1
WORKDIR /app
COPY main.py /app/main.py
USER 10001:10001
ENTRYPOINT ["python", "/app/main.py"]
