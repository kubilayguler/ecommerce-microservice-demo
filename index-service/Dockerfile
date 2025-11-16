# syntax=docker/dockerfile:1

FROM golang:1.24 AS build
WORKDIR /src
COPY go.mod go.sum ./
RUN go mod download
COPY . .
RUN CGO_ENABLED=0 GOOS=linux GOARCH=amd64 go build -o /bin/index-service ./

FROM gcr.io/distroless/base-debian12
ENV PORT=8090
EXPOSE 8090
COPY --from=build /bin/index-service /usr/local/bin/index-service
ENTRYPOINT ["/usr/local/bin/index-service"]
