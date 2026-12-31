import pandas as pd
from sqlalchemy import create_engine
from xgboost import XGBRegressor
from sklearn.model_selection import train_test_split
from sklearn.metrics import mean_squared_error, mean_absolute_error
from sklearn.metrics import mean_absolute_error, mean_squared_error
import numpy as np
import matplotlib.pyplot as plt

engine = create_engine(
    "postgresql+psycopg://postgres:your_password@localhost:5432/cricbase"
)

df = pd.read_sql("""
    WITH global_average AS (
        SELECT AVG(i.total_runs) AS global_average
        FROM innings i
    ), tournament_averages AS (
        SELECT
            m.tournament_id,
            AVG(i.total_runs) / ga.global_average AS tournament_factor
        FROM innings i
        CROSS JOIN global_average ga
        JOIN matches m ON i.match_id = m.id
        JOIN tournament_editions te ON m.tournament_id = te.id
        GROUP BY m.tournament_id, ga.global_average 
    ), ground_averages AS (
        SELECT 
            m.ground_id, 
            AVG(i.total_runs) / (ga.global_average) AS ground_factor
        FROM innings i
        JOIN matches m ON i.match_id = m.id
        CROSS JOIN global_average ga
        JOIN tournament_averages ta ON m.tournament_id = ta.tournament_id
        GROUP BY ga.global_average, m.ground_id, ta.tournament_factor)
    SELECT 
        (120 - d.delivery_count - 6*(o.over)) AS balls_left,
        d.wickets AS wickets_so_far,
        d.total AS total_so_far,
        ta.tournament_factor AS tournament_factor,
        ga.ground_factor AS ground_factor,
        i.total_runs AS total,
        m.tournament_id AS tournament_id
    FROM deliveries d 
    JOIN batting_performances bp1 ON d.batting_performance_id = bp1.id
    JOIN batting_performances bp2 ON d.non_striker_batting_performance_id = bp2.id
    JOIN overs o ON d.over_id = o.id 
    JOIN innings i ON o.inning_id = i.id 
    JOIN matches m ON i.match_id = m.id 
    JOIN tournament_averages ta ON m.tournament_id = ta.tournament_id
    JOIN ground_averages ga ON m.ground_id = ga.ground_id
    WHERE m.result_type != 'NO_RESULT'
    AND i.inning_number = 1;

""", engine)

print(df.head(200))

wf = pd.read_sql("""
    WITH global_average AS (
        SELECT AVG(i.total_runs) AS global_average
        FROM innings i
    ), tournament_averages AS (
        SELECT
            m.tournament_id,
            AVG(i.total_runs) / ga.global_average AS tournament_factor
        FROM innings i
        CROSS JOIN global_average ga
        JOIN matches m ON i.match_id = m.id
        JOIN tournament_editions te ON m.tournament_id = te.id
        GROUP BY m.tournament_id, ga.global_average
    ), ground_averages AS (
        SELECT 
            m.ground_id, 
            AVG(i.total_runs) / (ga.global_average * ta.tournament_factor) AS ground_factor
        FROM innings i
        JOIN matches m ON i.match_id = m.id
        CROSS JOIN global_average ga
        JOIN tournament_averages ta ON m.tournament_id = ta.tournament_id
        GROUP BY ga.global_average, m.ground_id, ta.tournament_factor)
    SELECT 
        (120 - d.delivery_count - 6*(o.over)) AS balls_left,
        d.wickets AS wickets_so_far,
        d.total AS total_so_far,
        ta.tournament_factor AS tournament_factor,
        ga.ground_factor AS ground_factor,
        i.total_runs AS total,
        m.tournament_id AS tournament_id
    FROM deliveries d LEFT JOIN wickets w ON d.wicket_id = w.id
    JOIN batting_performances bp1 ON d.batting_performance_id = bp1.id
    JOIN batting_performances bp2 ON d.non_striker_batting_performance_id = bp2.id
    JOIN overs o ON d.over_id = o.id
    JOIN innings i ON o.inning_id = i.id
    JOIN matches m ON i.match_id = m.id
    JOIN tournament_averages ta ON m.tournament_id = ta.tournament_id
    JOIN ground_averages ga ON m.ground_id = ga.ground_id
    WHERE m.result_type != 'NO_RESULT'
    AND i.inning_number = 1;
""", engine)

df["environment_factor"] = (df["tournament_factor"] * df["ground_factor"])
wf["environment_factor"] = (wf["tournament_factor"] * wf["ground_factor"])

# Split data into training and testing
train_df = df[df["tournament_id"] != 0]
test_df = df[df["tournament_id"] == 19]

features = [
    "balls_left",
    "wickets_so_far",
    "total_so_far",
    "environment_factor"
]

X_train = train_df[features]
y_train = train_df["total"]

X_test = test_df[features]
y_test = test_df["total"]
# Create model
model = XGBRegressor(
    n_estimators=300,
    max_depth=4,
    learning_rate=0.05,
    objective="reg:squarederror"
)

# Train
model.fit(X_train, y_train)
predictions = model.predict(X_test)


# Normal prediction
wf["predicted_total"] = model.predict(wf[features])
mae = mean_absolute_error(y_test, predictions)
rmse = np.sqrt(mean_squared_error(y_test, predictions))

print(f"MAE: {round(mae, 3)}")
print(f"RMSE: {round(rmse, 3)}")

# Prediction assuming one additional wicket
X_after_wicket = wf[features].copy()
X_after_wicket["wickets_so_far"] += 1

wf["predicted_total_after_wicket"] = model.predict(X_after_wicket)

# Wicket number after dismissal
wf["wickets_plus_one"] = wf["wickets_so_far"] + 1

wf.loc[
    wf["wickets_plus_one"] == 10,
    "predicted_total_after_wicket"
] = wf.loc[
    wf["wickets_plus_one"] == 10,
    "total_so_far"
]

# Calculate wicket value
wf["wicket_value"] = (
    wf["predicted_total"] - wf["predicted_total_after_wicket"]
)

wf["adjusted_wicket_value"] = (wf["wicket_value"] / wf["environment_factor"])

# Calculate over (0-19)
wf["over"] = 20 - (wf["balls_left"] // 6)

wicket_value_matrix = wf.pivot_table(
    columns="over",
    values="adjusted_wicket_value",
    aggfunc="mean"
).round(2)

print(wicket_value_matrix)
