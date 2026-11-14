FROM python:3.11-slim
WORKDIR /app
COPY requirements.txt requirements-heavy.txt ./
RUN pip install --no-cache-dir -r requirements.txt -r requirements-heavy.txt
COPY . .
CMD ["uvicorn", "cloud_copilot_hub:app", "--host", "0.0.0.0", "--port", "8000"]