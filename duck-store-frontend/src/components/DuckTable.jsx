import {
    Box, Paper, Table, TableBody, TableCell, TableContainer,
    TableHead, TableRow, TableSortLabel, Stack, IconButton, Tooltip
} from '@mui/material';

import EditOutlinedIcon from '@mui/icons-material/EditOutlined';

import DeleteOutlineIcon from '@mui/icons-material/DeleteOutlined';

import { CURRENCY } from '../constants/duckConstants';

const colorMap = {
    Red: '#DC2626',
    Green: '#16A34A',
    Yellow: '#EAB308',
    Black: '#171717'
};

const currencyFormatter = new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: CURRENCY
});

export default function DuckTable({ ducks, direction, onSort, onEdit, onDelete }) {
    return (
        <TableContainer component={Paper} elevation={0}
            sx={{ border: '1px solid #E2E8F0' }}>

            <Table aria-label="Duck inventory">
                <TableHead sx={{ backgroundColor: '#EDF2F7' }}>
                    <TableRow>
                        <TableCell>ID</TableCell>
                        <TableCell>Color</TableCell>
                        <TableCell>Size</TableCell>
                        <TableCell align="right">Unit Price (USD)</TableCell>

                        <TableCell align="right" sortDirection={direction}>
                            <TableSortLabel active direction={direction} onClick={onSort}>
                                Quantity
                            </TableSortLabel>
                        </TableCell>

                        <TableCell align="center">Actions</TableCell>
                    </TableRow>
                </TableHead>

                <TableBody>
                    {ducks.map((duck) => (
                        <TableRow key={duck.id} hover>
                            <TableCell>{duck.id}</TableCell>

                            <TableCell>
                                <Stack direction="row" alignItems="center" sx={{ gap: 1.5 }}>
                                    <Box sx={{
                                        width: 14,
                                        height: 14,
                                        borderRadius: '50%',
                                        backgroundColor: colorMap[duck.color]
                                    }} />
                                    {duck.color}
                                </Stack>
                            </TableCell>

                            <TableCell>{duck.size}</TableCell>

                            <TableCell align="right">
                                {currencyFormatter.format(duck.price)}
                            </TableCell>

                            <TableCell align="right">
                                {duck.quantity.toLocaleString('en-US')}
                            </TableCell>

                            <TableCell align="center">
                                <Stack direction="row" justifyContent="center" sx={{ gap: 1 }}>

                                    <Tooltip title="Edit Duck">
                                        <IconButton color="primary"
                                            aria-label={`Edit duck ${duck.id}`}
                                            onClick={() => onEdit(duck)}>
                                            <EditOutlinedIcon fontSize="small" />
                                        </IconButton>
                                    </Tooltip>

                                    <Tooltip title="Delete Duck">
                                        <IconButton color="error"
                                            aria-label={`Delete duck ${duck.id}`}
                                            onClick={() => onDelete(duck)}>
                                            <DeleteOutlineIcon fontSize="small" />
                                        </IconButton>
                                    </Tooltip>

                                </Stack>
                            </TableCell>
                        </TableRow>
                    ))}

                    {ducks.length === 0 && (
                        <TableRow>
                            <TableCell colSpan={6} align="center" sx={{ py: 5 }}>
                                No ducks available in the warehouse.
                            </TableCell>
                        </TableRow>
                    )}
                </TableBody>
            </Table>
        </TableContainer>
    );
}