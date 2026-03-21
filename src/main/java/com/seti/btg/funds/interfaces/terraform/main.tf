provider "aws" {
  region = "us-east-1"
}

# ==========================================
# TABLA 1: Funds
# ==========================================
resource "aws_dynamodb_table" "funds_table" {
  name         = "Funds"
  billing_mode = "PAY_PER_REQUEST"
  hash_key     = "PK"
  range_key    = "SK"

  attribute {
    name = "PK"
    type = "S"
  }
  attribute {
    name = "SK"
    type = "S"
  }

  tags = { Name = "Funds", Environment = "dev" }
}

resource "aws_dynamodb_table_item" "initial_funds" {
  for_each = {
    "550e8400-e29b-41d4-a716-446655440002" = { name = "FPV_BTG_PACTUAL_RECAUDADORA", amount = "75000",  cat = "FPV", state = true }
    "550e8400-e29b-41d4-a716-446655440006" = { name = "FPV_BTG_PACTUAL_ECOPETROL",   amount = "125000", cat = "FPV", state = true }
    "550e8400-e29b-41d4-a716-446655440007" = { name = "DEUDAPRIVADA",                amount = "50000",  cat = "FIC", state = true }
    "550e8400-e29b-41d4-a716-446655440008" = { name = "FDO_ACCIONES",                amount = "250000", cat = "FIC", state = true }
    "550e8400-e29b-41d4-a716-446655440009" = { name = "ACCIONES_PETROLEO",           amount = "100000", cat = "FIC", state = true }
  }

  table_name = aws_dynamodb_table.funds_table.name
  hash_key   = aws_dynamodb_table.funds_table.hash_key
  range_key  = aws_dynamodb_table.funds_table.range_key

  item = <<ITEM
{
  "PK":        {"S": "FUND#${each.key}"},
  "SK":        {"S": "METADATA"},
  "id":        {"S": "${each.key}"},
  "name":      {"S": "${each.value.name}"},
  "minAmount": {"S": "${each.value.amount}"},
  "category":  {"S": "${each.value.cat}"},
  "state":     {"BOOL": ${each.value.state}}
}
ITEM
}

# ==========================================
# TABLA 2: Customers
# ==========================================
resource "aws_dynamodb_table" "customers_table" {
  name         = "Customers"
  billing_mode = "PAY_PER_REQUEST"
  hash_key     = "PK"
  range_key    = "SK"

  attribute {
    name = "PK"
    type = "S"
  }
  attribute {
    name = "SK"
    type = "S"
  }
  attribute {
    name = "email"
    type = "S"
  }

  global_secondary_index {
    name            = "email-index"
    hash_key        = "email"
    projection_type = "ALL"
  }

  tags = { Name = "Customers", Environment = "dev" }
}

# ==========================================
# TABLA 3: ConfigurationSoft
# ==========================================
resource "aws_dynamodb_table" "configuration_table" {
  name         = "ConfigurationSoft"
  billing_mode = "PAY_PER_REQUEST"
  hash_key     = "PK"
  range_key    = "SK"

  attribute {
    name = "PK"
    type = "S"
  }
  attribute {
    name = "SK"
    type = "S"
  }

  tags = { Name = "ConfigurationSoft", Environment = "dev" }
}

resource "aws_dynamodb_table_item" "configuration_soft" {
  for_each = {
    "550e8400-e29b-41d4-a716-446655440000" = {
      name  = "Monto inicial del cliente"
      group = "customerModel"
      value = "500000"
      state = true
    }
  }

  table_name = aws_dynamodb_table.configuration_table.name
  hash_key   = aws_dynamodb_table.configuration_table.hash_key
  range_key  = aws_dynamodb_table.configuration_table.range_key

  item = <<ITEM
{
  "PK":    {"S": "CONFIG#${each.key}"},
  "SK":    {"S": "METADATA"},
  "id":    {"S": "${each.key}"},
  "name":  {"S": "${each.value.name}"},
  "group": {"S": "${each.value.group}"},
  "value": {"S": "${each.value.value}"},
  "state": {"BOOL": ${each.value.state}}
}
ITEM
}

# ==========================================
# TABLA 4: Transactions
# ==========================================
resource "aws_dynamodb_table" "transactions_table" {
  name         = "Transactions"
  billing_mode = "PAY_PER_REQUEST"
  hash_key     = "PK"
  range_key    = "SK"

  attribute {
    name = "PK"
    type = "S"
  }
  attribute {
    name = "SK"
    type = "S"
  }
  attribute {
    name = "userId"
    type = "S"
  }
  attribute {
    name = "fundId"
    type = "S"
  }
  attribute {
    name = "date"
    type = "N"
  }

  global_secondary_index {
    name            = "userId-index"
    hash_key        = "userId"
    range_key       = "date"
    projection_type = "ALL"
  }

  global_secondary_index {
    name            = "fundId-index"
    hash_key        = "fundId"
    range_key       = "date"
    projection_type = "ALL"
  }

  tags = { Name = "Transactions", Environment = "dev" }
}

# ==========================================
# NOTIFICACIONES
# ==========================================
resource "aws_sns_topic" "notifications_topic" {
  name = "fundModel-subscription-notifications"
}

# ==========================================
# COGNITO
# ==========================================
resource "aws_cognito_user_pool" "user_pool" {
  name = "btg-pactual-users"

  password_policy {
    minimum_length    = 8
    require_lowercase = true
    require_numbers   = true
    require_symbols   = true
    require_uppercase = true
  }

  schema {
    attribute_data_type = "String"
    name                = "email"
    required            = true
    mutable             = true
  }
}

resource "aws_cognito_user_group" "admins" {
  name         = "ADMIN"
  user_pool_id = aws_cognito_user_pool.user_pool.id
  description  = "Rol para administradores"
}

resource "aws_cognito_user_group" "customers" {
  name         = "CUSTOMER"
  user_pool_id = aws_cognito_user_pool.user_pool.id
  description  = "Rol para clientes"
}

resource "aws_cognito_user_pool_client" "client" {
  name         = "btg-funds-app-client"
  user_pool_id = aws_cognito_user_pool.user_pool.id

  explicit_auth_flows = [
    "ALLOW_USER_PASSWORD_AUTH",
    "ALLOW_REFRESH_TOKEN_AUTH"
  ]
}

# ==========================================
# IAM ROLE — Lambda
# ==========================================
resource "aws_iam_role" "lambda_role" {
  name = "btg-lambda-role"

  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Action    = "sts:AssumeRole"
      Effect    = "Allow"
      Principal = { Service = "lambda.amazonaws.com" }
    }]
  })
}

resource "aws_iam_role_policy_attachment" "lambda_basic" {
  role       = aws_iam_role.lambda_role.name
  policy_arn = "arn:aws:iam::aws:policy/service-role/AWSLambdaBasicExecutionRole"
}

resource "aws_iam_role_policy_attachment" "lambda_dynamo" {
  role       = aws_iam_role.lambda_role.name
  policy_arn = "arn:aws:iam::aws:policy/AmazonDynamoDBFullAccess"
}

resource "aws_iam_role_policy_attachment" "lambda_sns" {
  role       = aws_iam_role.lambda_role.name
  policy_arn = "arn:aws:iam::aws:policy/AmazonSNSFullAccess"
}

resource "aws_iam_role_policy_attachment" "lambda_cognito" {
  role       = aws_iam_role.lambda_role.name
  policy_arn = "arn:aws:iam::aws:policy/AmazonCognitoReadOnly"
}

# ==========================================
# S3 — Artefacto Lambda
# ==========================================
resource "aws_s3_bucket" "lambda_bucket" {
  bucket        = "btg-funds-lambda-artifacts"
  force_destroy = true

  tags = { Name = "btg-lambda-artifacts", Environment = "dev" }
}

resource "aws_s3_object" "lambda_jar" {
  bucket = aws_s3_bucket.lambda_bucket.id
  key    = "btg-0.0.1-SNAPSHOT.jar"
  source = "C:/Users/FREDY/Desktop/Prueba/SETI/Solucion/Backend/btg/target/btg-0.0.1-SNAPSHOT.jar"
  etag   = filemd5("C:/Users/FREDY/Desktop/Prueba/SETI/Solucion/Backend/btg/target/btg-0.0.1-SNAPSHOT.jar")
}

# ==========================================
# LAMBDA
# ==========================================
resource "aws_lambda_function" "btg_api" {
  function_name    = "btg-funds-api"
  runtime          = "java21"
  handler          = "com.seti.btg.funds.infrastructure.lambda.LambdaHandler::handleRequest"
  s3_bucket        = aws_s3_bucket.lambda_bucket.id
  s3_key           = aws_s3_object.lambda_jar.key
  source_code_hash = filebase64sha256("C:/Users/FREDY/Desktop/Prueba/SETI/Solucion/Backend/btg/target/btg-0.0.1-SNAPSHOT.jar")
  timeout          = 30
  memory_size      = 512
  role             = aws_iam_role.lambda_role.arn

  environment {
    variables = {
      DYNAMODB_TABLE_FUNDS         = "Funds"
      DYNAMODB_TABLE_CUSTOMERS     = "Customers"
      DYNAMODB_TABLE_CONFIGURATION = "ConfigurationSoft"
      DYNAMODB_TABLE_TRANSACTIONS  = "Transactions"
      SNS_TOPIC_ARN                = aws_sns_topic.notifications_topic.arn
      COGNITO_USER_POOL_ID         = aws_cognito_user_pool.user_pool.id
      COGNITO_CLIENT_ID            = aws_cognito_user_pool_client.client.id
      SPRING_PROFILES_ACTIVE       = "lambda"
      CORS_ALLOWED_ORIGINS         = "http://localhost:5173,http://btg-funds-frontend-978430483844.s3-website-us-east-1.amazonaws.com"
    }
  }

  depends_on = [
    aws_s3_object.lambda_jar,
    aws_dynamodb_table.funds_table,
    aws_dynamodb_table.customers_table,
    aws_dynamodb_table.configuration_table,
    aws_dynamodb_table.transactions_table,
    aws_sns_topic.notifications_topic,
    aws_cognito_user_pool.user_pool
  ]
}

resource "aws_lambda_permission" "api_gw" {
  statement_id  = "AllowAPIGatewayInvoke"
  action        = "lambda:InvokeFunction"
  function_name = aws_lambda_function.btg_api.function_name
  principal     = "apigateway.amazonaws.com"
  source_arn    = "${aws_apigatewayv2_api.btg_api_gw.execution_arn}/*/*"
}

# ==========================================
# API GATEWAY
# ==========================================
resource "aws_apigatewayv2_api" "btg_api_gw" {
  name          = "btg-funds-api-gw"
  protocol_type = "HTTP"
}

resource "aws_apigatewayv2_integration" "lambda_integration" {
  api_id                 = aws_apigatewayv2_api.btg_api_gw.id
  integration_type       = "AWS_PROXY"
  integration_uri        = aws_lambda_function.btg_api.invoke_arn
  payload_format_version = "1.0"
}

# ==========================================
# JWT AUTHORIZER
# ==========================================
resource "aws_apigatewayv2_authorizer" "cognito_jwt" {
  api_id           = aws_apigatewayv2_api.btg_api_gw.id
  authorizer_type  = "JWT"
  identity_sources = ["$request.header.Authorization"]
  name             = "cognito-jwt-authorizer"

  jwt_configuration {
    audience = [aws_cognito_user_pool_client.client.id]
    issuer   = "https://cognito-idp.us-east-1.amazonaws.com/${aws_cognito_user_pool.user_pool.id}"
  }
}

resource "aws_apigatewayv2_route" "auth_route" {
  api_id    = aws_apigatewayv2_api.btg_api_gw.id
  route_key = "ANY /auth/{proxy+}"
  target    = "integrations/${aws_apigatewayv2_integration.lambda_integration.id}"
}

resource "aws_apigatewayv2_route" "proxy_route" {
  api_id             = aws_apigatewayv2_api.btg_api_gw.id
  route_key          = "ANY /{proxy+}"
  target             = "integrations/${aws_apigatewayv2_integration.lambda_integration.id}"
  authorizer_id      = aws_apigatewayv2_authorizer.cognito_jwt.id
  authorization_type = "JWT"
}

resource "aws_apigatewayv2_stage" "default" {
  api_id      = aws_apigatewayv2_api.btg_api_gw.id
  name        = "$default"
  auto_deploy = true
}

resource "aws_apigatewayv2_route" "options_route" {
  api_id             = aws_apigatewayv2_api.btg_api_gw.id
  route_key          = "OPTIONS /{proxy+}"
  target             = "integrations/${aws_apigatewayv2_integration.lambda_integration.id}"
  authorization_type = "NONE"
}
resource "aws_apigatewayv2_route" "funds_route" {
  api_id             = aws_apigatewayv2_api.btg_api_gw.id
  route_key          = "GET /api/v1/fund/all-founts"
  target             = "integrations/${aws_apigatewayv2_integration.lambda_integration.id}"
  authorizer_id      = aws_apigatewayv2_authorizer.cognito_jwt.id
  authorization_type = "JWT"
}
# ==========================================
# OUTPUTS
# ==========================================
output "DYNAMODB_FUNDS_TABLE"         { value = aws_dynamodb_table.funds_table.name }
output "DYNAMODB_CUSTOMERS_TABLE"     { value = aws_dynamodb_table.customers_table.name }
output "DYNAMODB_CONFIGURATION_TABLE" { value = aws_dynamodb_table.configuration_table.name }
output "DYNAMODB_TRANSACTIONS_TABLE"  { value = aws_dynamodb_table.transactions_table.name }
output "SNS_TOPIC_ARN"                { value = aws_sns_topic.notifications_topic.arn }
output "COGNITO_USER_POOL_ID"         { value = aws_cognito_user_pool.user_pool.id }
output "COGNITO_CLIENT_ID"            { value = aws_cognito_user_pool_client.client.id }
output "API_GATEWAY_URL"              { value = aws_apigatewayv2_stage.default.invoke_url }
output "LAMBDA_FUNCTION_NAME"         { value = aws_lambda_function.btg_api.function_name }
output "S3_LAMBDA_BUCKET"             { value = aws_s3_bucket.lambda_bucket.bucket }